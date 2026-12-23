"""Testes unitários do armazenamento local do protótipo JARVIS."""

import json
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch

import memory


class MemoryTests(unittest.TestCase):
    def setUp(self):
        self.temp_dir = tempfile.TemporaryDirectory()
        self.memory_file = Path(self.temp_dir.name) / "memoria.json"
        self.patch_file = patch.object(memory, "ARQUIVO", self.memory_file)
        self.patch_file.start()
        self.addCleanup(self.patch_file.stop)
        self.addCleanup(self.temp_dir.cleanup)

    def test_missing_file_returns_empty_list(self):
        self.assertEqual(memory.carregar_memoria(), [])

    def test_add_and_read_annotation(self):
        memory.adicionar_memoria("  Comprar leite  ")
        self.assertEqual(memory.consultar_memoria(), ["Comprar leite"])

    def test_empty_annotation_is_rejected(self):
        with self.assertRaises(ValueError):
            memory.adicionar_memoria("   ")

    def test_invalid_json_is_reported(self):
        self.memory_file.write_text("{", encoding="utf-8")
        with self.assertRaises(RuntimeError):
            memory.carregar_memoria()

    def test_wrong_json_shape_is_reported(self):
        self.memory_file.write_text(json.dumps({"nota": "x"}), encoding="utf-8")
        with self.assertRaises(RuntimeError):
            memory.carregar_memoria()

    def test_non_string_items_are_reported(self):
        self.memory_file.write_text(json.dumps(["ok", 42]), encoding="utf-8")
        with self.assertRaises(RuntimeError):
            memory.carregar_memoria()

    def test_saved_text_preserves_unicode(self):
        memory.salvar_memoria(["ação", "coração"])
        raw = self.memory_file.read_text(encoding="utf-8")
        self.assertIn("ação", raw)
        self.assertEqual(memory.consultar_memoria(), ["ação", "coração"])

    def test_saving_non_string_items_is_rejected(self):
        with self.assertRaises(TypeError):
            memory.salvar_memoria(["válido", 10])


if __name__ == "__main__":
    unittest.main()
