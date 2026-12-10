#include <iostream>
#include <string>
using namespace std;

void XOR(string &data, const string &generator, int position)
{
    for (int i = 0; i < static_cast<int>(generator.length()); i++)
    {
        data[position + i] =
            (data[position + i] == generator[i]) ? '0' : '1';
    }
}

string calculateCRC(const string &data, const string &generator)
{
    int generatorLength = static_cast<int>(generator.length());
    string remainder = data + string(generatorLength - 1, '0');

    for (int i = 0; i <= static_cast<int>(remainder.length()) - generatorLength; i++)
    {
        if (remainder[i] == '1')
            XOR(remainder, generator, i);
    }

    return remainder.substr(remainder.length() - generatorLength + 1);
}

bool checkCRC(string received, const string &generator)
{
    int generatorLength = static_cast<int>(generator.length());

    for (int i = 0; i <= static_cast<int>(received.length()) - generatorLength; i++)
    {
        if (received[i] == '1')
            XOR(received, generator, i);
    }

    for (int i = static_cast<int>(received.length()) - generatorLength + 1;
         i < static_cast<int>(received.length()); i++)
    {
        if (received[i] == '1')
            return false;
    }

    return true;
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
    string data, generator, received;

    cout << "===== CRC ERROR DETECTION =====\n\n";
    cout << "Enter binary data: ";
    cin >> data;

    cout << "Enter binary generator: ";
    cin >> generator;

    if (!isBinary(data) || !isBinary(generator) || generator.length() < 2 || generator[0] != '1')
    {
        cout << "Invalid binary data or generator!\n";
        return 0;
    }

    string crc = calculateCRC(data, generator);
    string transmitted = data + crc;

    cout << "\n========== SENDER ==========\n";
    cout << "Original Data    : " << data << endl;
    cout << "CRC              : " << crc << endl;
    cout << "Transmitted Data : " << transmitted << endl;

    cout << "\n========== RECEIVER ==========\n";
    cout << "Enter received message: ";
    cin >> received;

    if (!isBinary(received) || received.length() < generator.length())
    {
        cout << "Invalid received message!\n";
        return 0;
    }

    if (checkCRC(received, generator))
        cout << "Status           : NO ERROR DETECTED\n";
    else
        cout << "Status           : ERROR DETECTED\n";

    return 0;
}
