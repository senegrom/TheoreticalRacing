"""The desktop's engine and its port may only change together (blood/engines.py). Needs neither JDK nor compiler."""
from pathlib import Path
import sys
import tempfile
import unittest
from unittest import mock

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / 'blood'))
import engines  # noqa: E402


class EngineTests(unittest.TestCase):
    def test_both_engines_are_the_ones_that_raced_the_same(self):
        engines.check()

    def test_comments_and_blanks_are_no_code(self):
        told = '/** What it\'s for. */\nint  a = b - -c; // "why"\nString s = "a  // b" + \'"\' /* no */;'
        self.assertEqual(engines.code(told), 'int a=b- -c;String s="a  // b"+\'"\';')
        self.assertNotEqual(engines.code('x = 12'), engines.code('x = 1'))

    def test_nothing_hides_behind_a_text_in_a_text(self):
        for one, other in (('f("${if a { "http://a" } else { "b" }}", 12)', 'f("${if a { "http://a" } else { "b" }}", 13)'),
                           ('s = "${if a { "/*" } else { "" }}"\nx = 12\n/** Told. */', 's = "${if a { "/*" } else { "" }}"\nx = 13\n/** Told. */'),
                           ('s = """\n  http://a 12\n  """;', 's = """\n  http://a 13\n  """;')):
            self.assertNotEqual(engines.code(one), engines.code(other))

    def test_the_order_of_the_files_is_the_same_everywhere(self):
        with tempfile.TemporaryDirectory() as name, mock.patch.object(engines, 'ROOT', Path(name)):
            (Path(name) / 'blood').mkdir()
            for file in ('b.blood', 'B2.blood', 'a.blood'):
                (Path(name) / 'blood' / file).write_text(file[0])
            told = engines.fingerprint('blood/')
        self.assertEqual(told, engines.hashlib.sha256(b'B2.blood\nB\na.blood\na\nb.blood\nb\n').hexdigest())


class RenewalTests(unittest.TestCase):
    """Two engines of a line each, whose logs the tests set."""

    def setUp(self):
        folder = tempfile.TemporaryDirectory()
        self.addCleanup(folder.cleanup)
        self.root, self.logs, self.asked = Path(folder.name), {'desktop': b'1 N\n2 E\n', 'port': b'1 N\n2 E\n'}, []
        for file, text in (('src/tr/logic/Ai.java', 'int far = 20;'), ('blood/ai.blood', 'const FAR: i32 = 20')):
            (self.root / file).parent.mkdir(parents=True)
            (self.root / file).write_text(text)
        stand_ins = dict(ROOT=self.root, RECORD=self.root / 'blood/races.txt', desktop=lambda _: 'desktop', port=lambda _: 'port', sessions=lambda _: None, call=lambda _, what: self.asked.append(what),
                         log_of=lambda command, race, folder: self.asked.append(command) or self.logs[command])
        for patch in (mock.patch.multiple(engines, **stand_ins), mock.patch('builtins.print')):
            patch.start()
            self.addCleanup(patch.stop)
        engines.write({engine: engines.fingerprint(engine) for engine in engines.ENGINES}, 'new', {'8 legacy 1 monaco 1': engines.checksum(self.logs['port'])})

    def change(self, file, text):
        (self.root / file).write_text(text)

    def renew(self, why=None):
        engines.renew(why, 1, self.root)

    def test_a_comment_needs_nothing(self):
        self.change('src/tr/logic/Ai.java', '// How far a car looks.\nint far = 20;\n')
        self.change('blood/ai_tests.blood', 'test "far" { assert FAR == 20 }')
        engines.check()

    def test_a_file_that_is_not_whole_is_refused(self):
        whole = engines.RECORD.read_text()
        for broken, says in ((whole.rsplit('\n', 2)[0], 'not whole'), (whole[:len(whole) // 2], 'not whole'), ('', 'not whole'), ('<<<<<<< HEAD\n' + whole, 'both sides of a merge')):
            engines.RECORD.write_text(broken)
            for refused in (engines.check, self.renew):
                with self.assertRaisesRegex(SystemExit, says):
                    refused()
        engines.RECORD.write_text(whole + '2 legacy 10 monaco 1 -\n')  # a race to be added
        engines.check()
        self.renew()
        self.assertEqual(len(engines.read()[2]), 2)

    def test_a_change_of_one_engine_alone_is_refused(self):
        for changed, text, other in (('src/tr/logic/Ai.java', 'int far = 18;', 'blood/ has not'), ('blood/ai.blood', 'const FAR: i32 = 18', 'src/tr/logic/ has not')):
            with self.subTest(changed):
                held = (self.root / changed).read_text()
                self.change(changed, text)
                for refused in (engines.check, self.renew):
                    with self.assertRaisesRegex(SystemExit, other):
                        refused()
                self.change(changed, held)
        self.assertEqual(self.asked, [])

    def test_a_change_of_both_is_recorded_when_all_races_go_the_same(self):
        self.change('src/tr/logic/Ai.java', 'int far = 18;')
        self.change('blood/ai.blood', 'const FAR: i32 = 18')
        with self.assertRaisesRegex(SystemExit, 'Race them again'):
            engines.check()
        self.logs['desktop'] = b'1 N\n2 W\n'
        with self.assertRaisesRegex(SystemExit, r'differs in 8 legacy 1 monaco 1:\n  desktop  2 W\n  port     2 E'):
            self.renew()
        self.logs['port'] = self.logs['desktop']
        self.asked.clear()
        self.renew()
        self.assertEqual(self.asked, ['desktop', 'port', 'write', 'build'])
        engines.check()
        self.assertEqual(engines.read()[1:], ('renewed after a change of both; 1 of the races before go otherwise now', {'8 legacy 1 monaco 1': engines.checksum(b'1 N\n2 W\n')}))

    def test_a_class_in_a_folder_of_its_own_counts(self):
        (self.root / 'blood/.blood').mkdir()  # the compiler's
        (self.root / 'blood/.blood/kept.blood').write_text('anything')
        engines.check()
        for name, text in (('src/tr/logic/duel/Endgame.java', 'class Endgame {}'), ('blood/duel/endgame.blood', 'namespace race.duel')):
            (self.root / name).parent.mkdir()
            (self.root / name).write_text(text)
            with self.assertRaises(SystemExit):
                engines.check()
            (self.root / name).unlink()
            engines.check()

    def test_the_recorded_sessions_stay_when_a_renewal_comes_to_nothing(self):
        session = self.root / 'blood/sessions/ai.txt.gz'
        session.parent.mkdir()
        session.write_bytes(b'before')
        self.change('src/tr/logic/Ai.java', 'int undo = 2;')
        self.change('blood/ai.blood', 'const UNDO: i32 = 3')
        for step in ('sessions', 'write'):  # The port answers otherwise; the disk is full.
            with mock.patch.multiple(engines, **{'call': lambda *_: session.write_bytes(b'after'), step: mock.Mock(side_effect=SystemExit(step))}), self.assertRaisesRegex(SystemExit, step):
                self.renew()
            self.assertEqual(session.read_bytes(), b'before')

    def test_a_fleet_of_the_changed_engine_is_raced_with_the_port(self):
        head = '# game log\n# candidate-slots 1,3\n# start-placement scatter\n# laps 3\nplayer1 name=A kind=AI1 start=1,1\nplayer2 name=B kind=AI2 start=2,1\n# turns:\n'
        path = self.root / 'fleet/2p/lobe1_s7.log'
        path.parent.mkdir(parents=True)
        path.write_bytes((head + '1 N\n').encode())
        self.logs['port'] = head.replace('# candidate-slots 1,3\n', '').encode() + b'1 N\n'
        engines.fleet('port', self.root / 'fleet', 1, self.root)
        self.logs['port'] += b'2 E\n'
        with self.assertRaisesRegex(SystemExit, r'differs in 2 scatter 3 lobe1 7:\n  desktop  None\n  port     2 E'):
            engines.fleet('port', self.root / 'fleet', 1, self.root)
        (path.parent / 'before').mkdir()
        (path.parent / 'before' / path.name).write_bytes((head + '1 W\n').encode())
        with self.assertRaisesRegex(SystemExit, 'Two logs of one race'):
            engines.fleet('port', self.root / 'fleet', 1, self.root)
        with self.assertRaisesRegex(SystemExit, 'holds no logs'):
            engines.fleet('port', self.root / 'nowhere', 1, self.root)

    def test_a_change_said_to_alter_nothing_has_to_give_the_recorded_logs(self):
        self.change('src/tr/logic/Ai.java', 'int distance = 20;')
        self.logs['desktop'] = b'1 N\n2 W\n'
        with self.assertRaisesRegex(SystemExit, 'the change in src/tr/logic/ does alter decisions'):
            self.renew('another name')
        # Nor when a race is added, which both engines race.
        engines.RECORD.write_text(engines.RECORD.read_text() + '2 legacy 10 monaco 1 -\n')
        self.logs['port'] = self.logs['desktop']
        with self.assertRaisesRegex(SystemExit, '1 of 2 races go otherwise on the desktop than in the port'):
            self.renew('another name')
        engines.RECORD.write_text(engines.RECORD.read_text().replace('2 legacy 10 monaco 1 -\n', ''))
        self.logs['port'] = self.logs['desktop'] = b'1 N\n2 E\n'
        self.asked.clear()
        self.renew('another\nname')
        self.assertEqual(self.asked, ['desktop', 'check'])
        engines.RECORD.write_text(engines.RECORD.read_text() + '2 legacy 10 monaco 1 -\n')
        self.change('src/tr/logic/Ai.java', 'int far  = 20;')
        self.asked.clear()
        self.renew('the old name')
        self.assertEqual(self.asked, ['desktop', 'desktop', 'port', 'check'])  # The port races only the new one.
        engines.RECORD.write_text(engines.RECORD.read_text().replace('2 races', '1 races').replace('2 legacy 10 monaco 1 ' + engines.checksum(self.logs['port']) + '\n', ''))
        self.change('src/tr/logic/Ai.java', 'int distance = 20;')
        self.renew('another\nname')
        self.assertEqual(engines.read()[1], 'renewed after a change of src/tr/logic/ alone: another name')
        engines.check()
        with self.assertRaisesRegex(SystemExit, 'none has changed'):
            self.renew('nothing at all')


if __name__ == '__main__':
    unittest.main()
