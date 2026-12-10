#include <iostream>
#include <string>
using namespace std;

char parity(char first, char second, char third, char fourth)
{
    int result = (first - '0') ^ (second - '0') ^
                 (third - '0') ^ (fourth - '0');
    return static_cast<char>('0' + result);
}

string hammingEncode(const string &data)
{
    if (data.length() == 4)
    {
        char p1 = parity(data[0], data[1], data[3], '0');
        char p2 = parity(data[0], data[2], data[3], '0');
        char p4 = parity(data[1], data[2], data[3], '0');

        return string() + p1 + p2 + data[3] + p4 +
               data[2] + data[1] + data[0];
    }

    char p1 = parity(data[0], data[1], data[3], data[4]);
    p1 = parity(p1, data[6], '0', '0');
    char p2 = parity(data[0], data[2], data[3], data[5]);
    p2 = parity(p2, data[6], '0', '0');
    char p4 = parity(data[1], data[2], data[3], '0');
    char p8 = parity(data[4], data[5], data[6], '0');

    return string() + p1 + p2 + data[0] + p4 + data[1] +
           data[2] + data[3] + p8 + data[4] + data[5] + data[6];
}

int findErrorPosition(const string &code)
{
    int error = 0;
    int bitCount = static_cast<int>(code.length());

    for (int parityPosition = 1; parityPosition <= bitCount; parityPosition *= 2)
    {
        int parityValue = 0;
        for (int position = 1; position <= bitCount; position++)
        {
            if ((position & parityPosition) != 0)
                parityValue ^= code[position - 1] - '0';
        }
        error += parityValue * parityPosition;
    }

    return error;
}

string hammingDecode(string code)
{
    int errorPosition = findErrorPosition(code);

    if (errorPosition == 0)
    {
        cout << "No error detected.\n";
    }
    else if (errorPosition <= static_cast<int>(code.length()))
    {
        cout << "Error detected at bit: " << errorPosition << endl;
        code[errorPosition - 1] = (code[errorPosition - 1] == '0') ? '1' : '0';
        cout << "Error corrected.\n";
    }
    else
    {
        cout << "Error position is outside the received code.\n";
    }

    return code;
}

string extractData(const string &code)
{
    string data;
    for (int position = 1; position <= static_cast<int>(code.length()); position++)
    {
        if ((position & (position - 1)) != 0)
            data += code[position - 1];
    }
    return data;
}

bool isBinary(const string &value)
{
    for (char bit : value)
    {
        if (bit != '0' && bit != '1')
            return false;
    }
    return true;
}

int main()
{
    string data, received;

    cout << "===== HAMMING ERROR CORRECTION =====\n\n";
    cout << "Enter 4-bit or 7-bit binary data: ";
    cin >> data;

    if ((data.length() != 4 && data.length() != 7) || !isBinary(data))
    {
        cout << "Only 4-bit or 7-bit binary data is allowed!\n";
        return 0;
    }

    string encoded = hammingEncode(data);

    cout << "\n========== SENDER ==========\n";
    cout << "Original Data : " << data << endl;
    cout << "Hamming Code  : " << encoded << endl;

    cout << "\n========== RECEIVER ==========\n";
    cout << "Enter received code: ";
    cin >> received;

    if (received.length() != encoded.length() || !isBinary(received))
    {
        cout << "Invalid received code!\n";
        return 0;
    }

    string corrected = hammingDecode(received);
    cout << "Corrected Code: " << corrected << endl;
    cout << "Original Data : " << extractData(corrected) << endl;

    return 0;
}
