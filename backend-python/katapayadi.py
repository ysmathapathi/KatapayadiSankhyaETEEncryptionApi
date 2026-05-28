DIGIT_TO_KATAPAYADI = {
    '0': ['ञ', 'न'],
    '1': ['क', 'ट', 'प', 'य'],
    '2': ['ख', 'ठ', 'फ', 'र'],
    '3': ['ग', 'ड', 'ब', 'ल'],
    '4': ['घ', 'ढ', 'भ', 'व'],
    '5': ['ङ', 'ण', 'म', 'श'],
    '6': ['च', 'त', 'स'],
    '7': ['छ', 'थ', 'ष'],
    '8': ['ज', 'द', 'ह'],
    '9': ['झ', 'ध'],
}

KATAPAYADI_TO_DIGIT = {
    char: digit
    for digit, chars in DIGIT_TO_KATAPAYADI.items()
    for char in chars
}

import random


def digits_to_sanskrit(decimal_string: str) -> str:
    return ''.join(random.choice(DIGIT_TO_KATAPAYADI[d]) for d in decimal_string)


def sanskrit_to_digits(phrase: str) -> str:
    digits = []
    for char in phrase:
        if char not in KATAPAYADI_TO_DIGIT:
            raise ValueError(f'Unsupported Katapayadi character: {char}')
        digits.append(KATAPAYADI_TO_DIGIT[char])
    return ''.join(digits)
