"""Tests of voice_helper.py's answers, with a stand-in voice, so they run without the voice installed:
python3 -m unittest discover -s production/voice-review
"""

import io
import json
import unittest

import voice_helper


class FakeVoice:
    def __init__(self):
        self.spoken = []

    def phonemize(self, words):
        return "ˈ" + words

    def speak(self, text, sounds, wav):
        if not text:
            raise ValueError("nothing to say")
        self.spoken.append((text, sounds, wav))


def answers(*requests):
    voice, replies = FakeVoice(), io.StringIO()
    voice_helper.serve(io.StringIO("".join(json.dumps(r) + "\n" for r in requests)), replies, voice)
    return [json.loads(line) for line in replies.getvalue().splitlines()], voice.spoken


class Serve(unittest.TestCase):
    def test_each_request_has_one_answer_in_order(self):
        found, spoken = answers({"phonemize": "kettle"}, {"speak": "/tˈɛst/", "sounds": True, "wav": "a.wav"})
        self.assertEqual(found, [{"sounds": "ˈkettle"}, {"wav": "a.wav"}])
        self.assertEqual(spoken, [("/tˈɛst/", True, "a.wav")])

    def test_an_error_is_answered_and_the_next_request_still_is(self):
        found, _ = answers({"speak": "", "sounds": False, "wav": "b.wav"}, {"phonemize": "net"})
        self.assertEqual(found, [{"error": "nothing to say"}, {"sounds": "ˈnet"}])


if __name__ == "__main__":
    unittest.main()
