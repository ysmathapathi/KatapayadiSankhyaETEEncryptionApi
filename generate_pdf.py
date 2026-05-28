from reportlab.lib.pagesizes import letter
from reportlab.pdfgen import canvas
from reportlab.lib.units import inch

INPUT_PATH = 'katapayadi_algorithm.txt'
OUTPUT_PATH = 'katapayadi_algorithm.pdf'

MAX_WIDTH = 7.5 * inch
LINE_HEIGHT = 12


def wrap_text(text, max_width, pdf_canvas, font_name='Helvetica', font_size=10):
    words = text.split(' ')
    lines = []
    current_line = ''
    for word in words:
        if current_line == '':
            candidate = word
        else:
            candidate = current_line + ' ' + word
        if pdf_canvas.stringWidth(candidate, font_name, font_size) <= max_width:
            current_line = candidate
        else:
            lines.append(current_line)
            current_line = word
    if current_line:
        lines.append(current_line)
    return lines


def main():
    c = canvas.Canvas(OUTPUT_PATH, pagesize=letter)
    c.setFont('Helvetica', 10)
    width, height = letter
    margin = inch
    y = height - margin

    with open(INPUT_PATH, 'r', encoding='utf-8') as f:
        for raw_line in f:
            line = raw_line.rstrip('\n')
            if not line:
                y -= LINE_HEIGHT
                if y < margin:
                    c.showPage()
                    c.setFont('Helvetica', 10)
                    y = height - margin
                continue
            # Use bold font for headings if line has Markdown heading
            if line.startswith('=') or line.startswith('-') or line.startswith('## '):
                # treat as normal text for simplicity
                pass
            wrapped = wrap_text(line, MAX_WIDTH, c)
            for wrapped_line in wrapped:
                c.drawString(margin, y, wrapped_line)
                y -= LINE_HEIGHT
                if y < margin:
                    c.showPage()
                    c.setFont('Helvetica', 10)
                    y = height - margin
    c.save()
    print(f'PDF generated: {OUTPUT_PATH}')


if __name__ == '__main__':
    main()
