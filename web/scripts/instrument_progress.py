"""Insert output-only telemetry into the browser copy, never the source engine.

Erasing the tagged added lines must recover the byte-identical original text.
No expression, branch, loop bound, order, return or AI search is replaced.
"""
TAG = ' // browser-progress'


def instrument(source: str) -> str:
    result = source

    def after(anchor, statement, count=1, *, expression=False):
        nonlocal result
        actual = result.count(anchor)
        if actual != count:
            raise RuntimeError(f'Progress hook drift: {anchor!r}: expected {count}, found {actual}')
        indent = anchor.splitlines()[-1].split(anchor.splitlines()[-1].lstrip())[0]
        code = statement if expression else 'tr.browser.Progress.' + statement
        result = result.replace(anchor, anchor + '\n' + indent + '\t' + code + TAG)

    for anchor, label, stage in [
        ('\tvoid computeDistMap() {', 'Mapping track distances', 2),
        ('\t\taliveSpan = 2 * aliveVMAX + 1;', 'Listing the moves of every road cell', 3),
        ('\t\tfinal long tMoves = System.nanoTime();', 'Scanning finish approaches', 4),
        ('\tprivate int[] roomyStates() {', 'Building manoeuvring maps', 5),
        ('\tprivate byte[] brakeOnce(final byte[] in) {', 'Computing braking maps', 5),
        ('\tvoid computeGateMaps(final java.awt.geom.Line2D[] gates) {', 'Resolving lap checkpoints', 6),
    ]:
        after(anchor, f'begin("{label}", {stage});')
    # The daemon builds the exact race map after the lap maps; it is stage 9
    # whether computed starts need it or the AI races on it.
    after('\t\t\t\tif (!game.dumpsReachOnly()) { // a reach dump exits: no race follows',
          'if (game.lapGates != null && game.hasAiPlayer()) tr.browser.Progress.exactMap();',
          expression=True)
    after('\t\t\t\treachabilityFailure = failure;\n\t\t\t} finally {',
          'if (reachabilityFailure == null) tr.browser.Progress.complete();', expression=True)
    # Distinct signatures for each real checkpoint pass, including convergence.
    after('\tprivate short[] computeGateMap(final int gate, final short[] nextMap) {', 'begin(gate == 0 ? "Lap route to finish" : "Lap route to checkpoint " + gate);')
    after('\tprivate int[] computeRobustReach(final int gate, final int[] nextRobust) {',
          'begin(gate == 0 ? "Lap safety at finish" : "Lap safety at checkpoint " + gate, 7);')
    # Unknown-length searches: show explored states and an indeterminate bar.
    anchor = '\t\tfor (int i = 0; i < found.count; i++) {'
    if result.count(anchor) != 2:
        raise RuntimeError('Progress hook drift: BFS count changed')
    result = result.replace(anchor, '\t\ttr.browser.Progress.searching();' + TAG + '\n' + anchor
                            + '\n\t\t\tif ((i & 2047) == 0) tr.browser.Progress.explored(i);' + TAG)
    if strip(result) != source:
        raise RuntimeError('Progress instrumentation changed engine code')
    return result


def strip(source: str) -> str:
    return ''.join(line for line in source.splitlines(keepends=True) if not line.rstrip('\n').endswith(TAG))


def instrument_moves(source: str) -> str:
    """The two scans over the board that list the road's cells and their moves."""
    anchor = '\t\t\tfor (int x = 0; x < width; x++) {'
    if source.count(anchor) != 2:
        raise RuntimeError(f'Road-moves progress hook drift: {anchor!r}')
    # One bar for both: a scan that starts again at 0 would show nothing until it passed the first one's end.
    result = source.replace(anchor, anchor + '\n\t\t\t\ttr.browser.Progress.scan(x, 2 * width);' + TAG, 1)
    second = result.rindex(anchor) + len(anchor)
    result = result[:second] + '\n\t\t\t\ttr.browser.Progress.scan(width + x, 2 * width);' + TAG + result[second:]
    if strip(result) != source:
        raise RuntimeError('Road-moves progress instrumentation changed engine code')
    return result


def instrument_game(source: str) -> str:
    result = source
    for anchor, statement in [
        ('\tprivate void buildTrackGeometry() {', 'geometry();'),
        ('\t\tcomputeLapGates();', 'plan(lapGates != null, needsInformedStartMaps(), hasAiPlayer());'),
    ]:
        if result.count(anchor) != 1:
            raise RuntimeError(f'Geometry progress hook drift: {anchor!r}')
        result = result.replace(anchor, anchor + '\n\t\ttr.browser.Progress.' + statement + TAG)
    if strip(result) != source:
        raise RuntimeError('Geometry progress instrumentation changed engine code')
    return result


def instrument_optimal(source: str) -> str:
    """Output-only counters for the previously invisible full-race potential."""
    result = source
    hooks = [
        ('\t\tfinal int[] seen = new int[road.legal.length * stages];',
         '\t\ttr.browser.Progress.begin("Exact full-race map — scanning finish approaches", 9);'),
    ]
    for anchor, code in hooks:
        if result.count(anchor) != 1:
            raise RuntimeError(f'Optimal-map progress hook drift: {anchor!r}')
        result = result.replace(anchor, anchor + '\n' + code + TAG)
    anchor = '\t\twhile (!frontier.isEmpty()) {'
    if result.count(anchor) != 1:
        raise RuntimeError(f'Optimal-map progress hook drift: {anchor!r}')
    result = result.replace(anchor, '\t\ttr.browser.Progress.searching();' + TAG
                            + '\n\t\tint browserOptimalProgress = 0;' + TAG + '\n' + anchor)
    result = result.replace(anchor, anchor + '\n\t\t\tif (((++browserOptimalProgress) & 2047) == 0) tr.browser.Progress.explored(browserOptimalProgress);' + TAG)
    if strip(result) != source:
        raise RuntimeError('Optimal-map instrumentation changed engine code')
    return result


def instrument_placement(source: str) -> str:
    """The shared candidate scan is the last finite preparation stage."""
    result = source
    hooks = [
        ('    static Analysis prepare(final RaceGame game) {',
         '        tr.browser.Progress.alternatives();'),
        ('        for (int x = xMin; x <= xMax; x++) {',
         '            tr.browser.Progress.scan(x - xMin, xMax - xMin + 1);'),
    ]
    for anchor, code in hooks:
        if result.count(anchor) != 1:
            raise RuntimeError(f'Starting-alternatives progress hook drift: {anchor!r}')
        result = result.replace(anchor, anchor + '\n' + code + TAG)
    if strip(result) != source:
        raise RuntimeError('Starting-alternatives instrumentation changed engine code')
    return result
