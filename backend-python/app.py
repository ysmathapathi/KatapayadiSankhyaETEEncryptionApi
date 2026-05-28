import argparse
from crypto import encrypt_text, decrypt_text
from firestore import save_message, list_messages


def main():
    parser = argparse.ArgumentParser(description='Katapayadi backend for Python')
    subparsers = parser.add_subparsers(dest='command')

    encrypt_parser = subparsers.add_parser('encrypt')
    encrypt_parser.add_argument('message')
    encrypt_parser.add_argument('password')

    decrypt_parser = subparsers.add_parser('decrypt')
    decrypt_parser.add_argument('phrase')
    decrypt_parser.add_argument('password')

    send_parser = subparsers.add_parser('send')
    send_parser.add_argument('message')
    send_parser.add_argument('password')
    send_parser.add_argument('sender')
    send_parser.add_argument('receiver')

    list_parser = subparsers.add_parser('list')

    args = parser.parse_args()

    if args.command == 'encrypt':
        result = encrypt_text(args.message, args.password)
        print('Katapayadi phrase:', result['phrase'])
        print('SHA-256 hash:', result['hash'])
    elif args.command == 'decrypt':
        text = decrypt_text(args.phrase, args.password)
        print('Decrypted text:', text)
    elif args.command == 'send':
        result = encrypt_text(args.message, args.password)
        message_id = save_message(result['phrase'], args.sender, args.receiver, result['hash'])
        print('Saved message id:', message_id)
        print('Katapayadi phrase:', result['phrase'])
        print('SHA-256 hash:', result['hash'])
    elif args.command == 'list':
        messages = list_messages()
        for msg in messages:
            print(msg)
    else:
        parser.print_help()


if __name__ == '__main__':
    main()
