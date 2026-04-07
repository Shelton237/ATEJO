import sys
from pathlib import Path


def convert(md_path: Path, docx_path: Path) -> None:
    try:
        from docx import Document
    except Exception as e:
        raise SystemExit("python-docx n'est pas installé. Installez-le puis réessayez.")

    document = Document()

    def add_heading(text: str, level: int):
        document.add_heading(text.strip(), level=level)

    def add_paragraph(text: str, style: str | None = None):
        if style:
            document.add_paragraph(text.rstrip("\n"), style=style)
        else:
            document.add_paragraph(text.rstrip("\n"))

    in_ul = False
    in_ol = False

    for raw in md_path.read_text(encoding="utf-8").splitlines():
        line = raw.rstrip("\n").rstrip()
        if not line:
            in_ul = False
            in_ol = False
            add_paragraph("")
            continue

        # Headings
        if line.startswith("### "):
            in_ul = in_ol = False
            add_heading(line[4:], 3)
            continue
        if line.startswith("## "):
            in_ul = in_ol = False
            add_heading(line[3:], 2)
            continue
        if line.startswith("# "):
            in_ul = in_ol = False
            add_heading(line[2:], 1)
            continue

        # Horizontal rule or separators
        if line.strip("-") == "" and len(line) >= 3:
            in_ul = in_ol = False
            add_paragraph("—" * 24)
            continue

        # Unordered list
        if line.startswith("- "):
            in_ol = False
            in_ul = True
            add_paragraph(line[2:], style="List Bullet")
            continue

        # Ordered list (formats like `1) ` or `1. `)
        stripped = line.lstrip()
        num_item = False
        for sep in (") ", ". "):
            # Very simple detection for 1) item or 1. item
            if len(stripped) > 3 and stripped[0].isdigit() and stripped[1:3] == sep:
                num_item = True
                content = stripped[3:]
                break
        if not num_item:
            # alternate format '1)text' without space
            if len(stripped) > 2 and stripped[0].isdigit() and stripped[1] in (")", "."):
                num_item = True
                content = stripped[2:].lstrip()

        if num_item:
            in_ul = False
            in_ol = True
            add_paragraph(content, style="List Number")
            continue

        # Images: keep caption as text if present (do not embed here)
        if line.startswith("!["):
            # Example: ![Alt](images/file.png)
            caption = line[2: line.find("]")] if "]" in line else "Image"
            add_paragraph(f"[Image] {caption}")
            continue

        # Default: plain paragraph
        add_paragraph(line)

    # Save
    document.save(str(docx_path))


def main():
    if len(sys.argv) != 3:
        print("Usage: python scripts/md_to_docx.py <input.md> <output.docx>")
        raise SystemExit(2)
    md = Path(sys.argv[1])
    out = Path(sys.argv[2])
    if not md.exists():
        raise SystemExit(f"Fichier introuvable: {md}")
    out.parent.mkdir(parents=True, exist_ok=True)
    convert(md, out)
    print(f"DOCX généré: {out}")


if __name__ == "__main__":
    main()

