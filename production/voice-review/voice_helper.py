"""The voice review's link to the Kokoro voice, the only part of the review in Python (decision 0036): the review's Java
server starts it, and it answers each JSON line on its input with one on its output. {"phonemize": words} answers
{"sounds": ...}, the words' sounds; {"speak": text, "sounds": false, "wav": path} voices text as speak-kokoro.py does,
and with "sounds": true voices text that is all sounds. An error answers {"error": ...}. The voice's model is loaded
once, so each answer comes quickly; voicing goes through speak-kokoro.py's own handling of sounds given exactly.
"""

import importlib.util
import json
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))


def serve(requests, replies, voice):
    """Answers each request with one line; voice has phonemize(words) and speak(text, sounds, wav)."""
    for line in requests:
        request = json.loads(line)
        try:
            if "phonemize" in request:
                answer = {"sounds": voice.phonemize(request["phonemize"])}
            else:
                voice.speak(request["speak"], request["sounds"], request["wav"])
                answer = {"wav": request["wav"]}
        except Exception as e:  # noqa: BLE001 - any error goes to the page, and the helper keeps answering
            answer = {"error": str(e)}
        replies.write(json.dumps(answer, ensure_ascii=False) + "\n")
        replies.flush()


class Kokoro:
    """The voice, as speak-kokoro.py sets it up: voice and speed from KOKORO_VOICE and KOKORO_SPEED."""

    def __init__(self):
        import soundfile
        from kokoro_onnx import Kokoro as Model
        from kokoro_onnx.tokenizer import Tokenizer

        script = os.path.join(HERE, "..", "deck-voice", "speak-kokoro.py")
        spec = importlib.util.spec_from_file_location("speak", script)
        self.speak_kokoro = importlib.util.module_from_spec(spec)
        spec.loader.exec_module(self.speak_kokoro)
        models = os.environ.get("KOKORO_MODELS", os.path.join(HERE, "..", "..", "build", "voice"))
        self.model = Model(os.path.join(models, "kokoro-v1.0.onnx"), os.path.join(models, "voices-v1.0.bin"))
        self.tokenizer = Tokenizer()
        self.soundfile = soundfile
        self.settings = dict(
            voice=os.environ.get("KOKORO_VOICE", "bf_emma"),
            speed=float(os.environ.get("KOKORO_SPEED", "1.0")),
            lang="en-gb",
        )

    def phonemize(self, words):
        return self.tokenizer.phonemize(words, "en-gb")

    def speak(self, text, sounds, wav):
        if sounds:
            samples, rate = self.model.create(text, is_phonemes=True, **self.settings)
        elif self.speak_kokoro.SOUNDS.search(text):
            given = self.speak_kokoro.to_sounds(text, self.phonemize)
            samples, rate = self.model.create(given, is_phonemes=True, **self.settings)
        else:
            samples, rate = self.model.create(text, **self.settings)
        self.soundfile.write(wav, samples, rate)


if __name__ == "__main__":
    replies, sys.stdout = sys.stdout, sys.stderr  # only answers go to the output; anything printed goes to errors
    sys.stdin.reconfigure(encoding="utf-8")
    replies.reconfigure(encoding="utf-8")
    serve(sys.stdin, replies, Kokoro())
