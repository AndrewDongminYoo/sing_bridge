"""Render the catalog's original spoken timeline locally; never upload it."""

import json
import re
import shutil
import subprocess  # nosec B404 - fixed local media tools; no shell or external input.
from pathlib import Path

# cspell:words adelay amix apad asplit atrim faststart ffprobe libx movflags nokey noprint showwaves WEBVTT

ROOT = Path(__file__).resolve().parents[1]
CATALOG = ROOT / (
    "shared/src/commonMain/kotlin/io/github/andrewdongminyoo/"
    "singbridge/YouTubeCatalog.kt"
)
OUTPUT = ROOT / "build/catalog-demo"


def timestamp(seconds: float, separator: str) -> str:
    milliseconds = round(seconds * 1000)
    return (
        f"{milliseconds // 3600000:02}:{milliseconds // 60000 % 60:02}:"
        f"{milliseconds // 1000 % 60:02}{separator}{milliseconds % 1000:03}"
    )


def main() -> None:
    ffmpeg = shutil.which("ffmpeg")
    ffprobe = shutil.which("ffprobe")
    if not ffmpeg or not ffprobe:
        raise RuntimeError("FFmpeg tools must be installed before generating the demo")
    match = re.search(
        r'private val sampleTimelineJson = """(.*?)"""', CATALOG.read_text(), re.S
    )
    if not match:
        raise ValueError("Missing sample timeline")
    timeline = json.loads(match[1])
    OUTPUT.mkdir(parents=True, exist_ok=True)
    captions = []
    inputs = []
    filters = []
    for index, line in enumerate(timeline[:-1]):
        speech = OUTPUT / f"phrase-{index + 1}.aiff"
        subprocess.run(  # nosec B603 - fixed arguments and repository-owned example text.
            [
                "/usr/bin/say",
                "-v",
                "Kyoko",
                "-r",
                "140",
                "-o",
                str(speech),
                line["text"],
            ],
            check=True,
        )
        duration = float(
            subprocess.check_output(  # nosec B603 - resolved tool and generated local file.
                [
                    ffprobe,
                    "-v",
                    "error",
                    "-show_entries",
                    "format=duration",
                    "-of",
                    "default=noprint_wrappers=1:nokey=1",
                    str(speech),
                ],
                text=True,
            )
        )
        end = timeline[index + 1]["time"]
        if duration > end - line["time"] - 0.25:
            raise ValueError(f"Phrase {index + 1} exceeds its timeline slot")
        inputs.extend(["-i", str(speech)])
        delay = round(line["time"] * 1000)
        filters.append(f"[{index}:a]adelay={delay}:all=1[p{index}]")
        captions.append((line["time"], end, line["text"]))
    srt = OUTPUT / "catalog-demo.srt"
    srt.write_text(
        "\n\n".join(
            f"{index}\n{timestamp(start, ',')} --> {timestamp(end, ',')}\n{text}"
            for index, (start, end, text) in enumerate(captions, 1)
        )
        + "\n"
    )
    (OUTPUT / "catalog-demo.vtt").write_text(
        "WEBVTT\n\n"
        + "\n\n".join(
            f"{timestamp(start, '.')} --> {timestamp(end, '.')}\n{text}"
            for start, end, text in captions
        )
        + "\n"
    )
    count = len(captions)
    filters.append(
        "".join(f"[p{index}]" for index in range(count))
        + f"amix=inputs={count}:normalize=0,apad=whole_dur=28,atrim=0:28,asplit=2[a][wave]"
    )
    filters.append("[wave]showwaves=s=960x540:mode=line:rate=25:colors=0x74c8a5[v]")
    subprocess.run(  # nosec B603 - fixed arguments and repository-owned example text.
        [
            ffmpeg,
            "-hide_banner",
            "-loglevel",
            "error",
            "-y",
            *inputs,
            "-i",
            str(srt),
            "-filter_complex",
            ";".join(filters),
            "-map",
            "[v]",
            "-map",
            "[a]",
            "-map",
            f"{count}:s",
            "-c:v",
            "libx264",
            "-threads",
            "2",
            "-pix_fmt",
            "yuv420p",
            "-c:a",
            "aac",
            "-c:s",
            "mov_text",
            "-disposition:s:0",
            "default",
            "-metadata:s:s:0",
            "language=jpn",
            "-t",
            "28",
            "-movflags",
            "+faststart",
            str(OUTPUT / "catalog-demo.mp4"),
        ],
        check=True,
    )
    print("Generated build/catalog-demo/catalog-demo.mp4 and matching SRT/VTT captions")


if __name__ == "__main__":
    main()
