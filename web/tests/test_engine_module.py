"""The checked-in engine belongs to its sources."""
import json
from pathlib import Path
import shutil
import sys
import tempfile
import unittest

WEB = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(WEB / 'scripts'))
import engine_module  # noqa: E402


class EngineModuleTests(unittest.TestCase):
    def test_the_module_was_built_from_the_sources_as_they_are(self):
        engine_module.check()

    def test_a_change_of_either_side_is_noticed(self):
        with tempfile.TemporaryDirectory() as folder:
            blood, module = Path(folder) / 'blood', Path(folder) / 'race.wasm'
            blood.mkdir()
            for path in engine_module.files():
                shutil.copyfile(path, blood / path.name)
            shutil.copyfile(engine_module.MODULE, module)
            held = engine_module.SOURCES, engine_module.MODULE
            engine_module.SOURCES, engine_module.MODULE = blood, module
            try:
                engine_module.check()
                source = blood / 'think.blood'
                source.write_bytes(source.read_bytes() + b'\n')
                with self.assertRaisesRegex(SystemExit, r'\(sources\)'):
                    engine_module.check()
                shutil.copyfile(held[0] / 'think.blood', source)
                (blood / 'new.blood').write_text('namespace race.new\n')
                with self.assertRaisesRegex(SystemExit, r'\(sources\)'):
                    engine_module.check()
                (blood / 'new.blood').unlink()
                module.write_bytes(module.read_bytes() + b'\0')
                with self.assertRaisesRegex(SystemExit, r'\(module\)'):
                    engine_module.check()
            finally:
                engine_module.SOURCES, engine_module.MODULE = held

    def test_the_workflow_installs_the_compiler_that_the_record_names(self):
        workflow = (WEB.parent / '.github/workflows/browser.yml').read_text(encoding='utf-8')
        record = json.loads(engine_module.RECORD.read_text(encoding='utf-8'))
        self.assertIn(f"blood-{record['blood']}-linux-x86_64.tar.gz", workflow)
        self.assertRegex(workflow, r'[0-9a-f]{64}  blood\.tar\.gz')
        self.assertIn('python3 web/scripts/engine_module.py verify', workflow)


if __name__ == '__main__':
    unittest.main()
