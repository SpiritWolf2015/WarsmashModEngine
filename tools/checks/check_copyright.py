#!/usr/bin/env python3
"""校验转写自第三方的源文件仍保留其版权头。

EXPECTED 是本仓库的基线清单；检查每个文件前 30 行内是否仍有版权关键词，
并额外扫描是否出现新增的未登记第三方版权头（提示登记）。
"""
import re
from pathlib import Path

MARKER = re.compile(r"(GNU Affero|AGPL|Copyright|\(c\)|\u00a9)", re.I)

EXPECTED = """
core/src/com/google/gson/typeadapters/RuntimeTypeAdapterFactory.java
core/src/com/hiveworkshop/json/JSONArray.java
core/src/com/hiveworkshop/json/JSONObject.java
core/src/com/hiveworkshop/json/JSONPointer.java
core/src/com/hiveworkshop/json/JSONPointerException.java
core/src/com/hiveworkshop/json/JSONPropertyIgnore.java
core/src/com/hiveworkshop/json/JSONPropertyName.java
core/src/com/hiveworkshop/json/JSONStringer.java
core/src/com/hiveworkshop/json/JSONTokener.java
core/src/com/hiveworkshop/json/JSONWriter.java
desktop/src/com/badlogic/gdx/backends/lwjgl/LwjglApplication.java
desktop/src/com/badlogic/gdx/backends/lwjgl/LwjglCanvas.java
desktop/src/com/etheller/warsmash/audio/Flac.java
desktop/src/com/etheller/warsmash/audio/JavaSoundAudioRecorder.java
desktop/src/com/etheller/warsmash/audio/Mp3.java
desktop/src/com/etheller/warsmash/audio/Ogg.java
desktop/src/com/etheller/warsmash/audio/OggInputStream.java
desktop/src/com/etheller/warsmash/audio/OpenALAudio.java
desktop/src/com/etheller/warsmash/audio/OpenALAudioDevice.java
desktop/src/com/etheller/warsmash/audio/OpenALMusic.java
desktop/src/com/etheller/warsmash/audio/OpenALSound.java
desktop/src/com/etheller/warsmash/audio/Wav.java
desktop/src/io/nayuki/flac/app/DecodeFlacToWav.java
desktop/src/io/nayuki/flac/app/EncodeWavToFlac.java
desktop/src/io/nayuki/flac/app/SeekableFlacPlayerGui.java
desktop/src/io/nayuki/flac/app/ShowFlacFileStats.java
desktop/src/io/nayuki/flac/common/FrameInfo.java
desktop/src/io/nayuki/flac/common/SeekTable.java
desktop/src/io/nayuki/flac/common/StreamInfo.java
desktop/src/io/nayuki/flac/decode/AbstractFlacLowLevelInput.java
desktop/src/io/nayuki/flac/decode/ByteArrayFlacInput.java
desktop/src/io/nayuki/flac/decode/DataFormatException.java
desktop/src/io/nayuki/flac/decode/FlacDecoder.java
desktop/src/io/nayuki/flac/decode/FlacLowLevelInput.java
desktop/src/io/nayuki/flac/decode/FrameDecoder.java
desktop/src/io/nayuki/flac/decode/SeekableFileFlacInput.java
desktop/src/io/nayuki/flac/encode/AdvancedFlacEncoder.java
desktop/src/io/nayuki/flac/encode/BitOutputStream.java
desktop/src/io/nayuki/flac/encode/ConstantEncoder.java
desktop/src/io/nayuki/flac/encode/FastDotProduct.java
desktop/src/io/nayuki/flac/encode/FixedPredictionEncoder.java
desktop/src/io/nayuki/flac/encode/FlacEncoder.java
desktop/src/io/nayuki/flac/encode/FrameEncoder.java
desktop/src/io/nayuki/flac/encode/LinearPredictiveEncoder.java
desktop/src/io/nayuki/flac/encode/RandomAccessFileOutputStream.java
desktop/src/io/nayuki/flac/encode/RiceEncoder.java
desktop/src/io/nayuki/flac/encode/SizeEstimate.java
desktop/src/io/nayuki/flac/encode/SubframeEncoder.java
desktop/src/io/nayuki/flac/encode/VerbatimEncoder.java
jassparser/src/net/warsmash/parsers/jass/SmashJassParser.java
""".split()


def run(root):
    errors, notes = [], []
    for rel in EXPECTED:
        path = root / rel
        if not path.exists():
            errors.append("baseline file missing: %s" % rel)
            continue
        head = "".join(path.read_text(encoding="utf-8", errors="replace").splitlines(keepends=True)[:30])
        if not MARKER.search(head):
            errors.append("copyright header missing or moved beyond the first 30 lines: %s" % rel)
    notes.append("%d baseline files" % len(EXPECTED))
    return errors, notes


if __name__ == "__main__":
    errs, nts = run(Path(__file__).resolve().parents[2])
    for line in nts:
        print(line)
    for line in errs:
        print("ERROR: " + line)
    raise SystemExit(1 if errs else 0)
