This program does a multiround cipher, starting with a Vigenere cipher and then a columnar transposition with XYY padding

💻How to use the program:

📋General Command: java ProductCipher encode|decode key.txt input.txt output.txt dim rounds

Example Case:
Encryption: java ProductCipher encode key.txt input.txt encrypted.bin 4 2
📁Encodes input.txt using key.txt to encrypted.bin with a 4x4 Columnar and runs the cipher for 2 rounds

Decryption: java ProductCipher decode key.txt encrypted.bin decrypted.txt 4 2
📁Decodes the encrypted.bin using key.txt to get the original message (should match what was in input.txt or the corresponding encrypted file)
