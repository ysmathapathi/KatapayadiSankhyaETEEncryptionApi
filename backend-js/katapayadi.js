const digitToKatapayadi = {
  '0': ['ञ', 'न'],
  '1': ['क', 'ट', 'प', 'य'],
  '2': ['ख', 'ठ', 'फ', 'र'],
  '3': ['ग', 'ड', 'ब', 'ल'],
  '4': ['घ', 'ढ', 'भ', 'व'],
  '5': ['ङ', 'ण', 'म', 'श'],
  '6': ['च', 'त', 'स'],
  '7': ['छ', 'थ', 'ष'],
  '8': ['ज', 'द', 'ह'],
  '9': ['झ', 'ध']
}

const katapayadiToDigit = Object.fromEntries(
  Object.entries(digitToKatapayadi).flatMap(([digit, chars]) =>
    chars.map((char) => [char, digit])
  )
)

export function digitsToSanskrit(decimalString) {
  return Array.from(decimalString, (digit) => {
    const options = digitToKatapayadi[digit]
    const randomIndex = Math.floor(Math.random() * options.length)
    return options[randomIndex]
  }).join('')
}

export function sanskritToDigits(sanskritPhrase) {
  return Array.from(sanskritPhrase, (char) => {
    const digit = katapayadiToDigit[char]
    if (!digit) {
      throw new Error(`Unsupported Katapayadi character: ${char}`)
    }
    return digit
  }).join('')
}
