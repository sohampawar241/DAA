#include <iostream>
#include <string>
using namespace std;

// XOR operation
void XOR(string &data, const string &key, int pos)
{
    for (int i = 0; i < key.length(); i++)
    {
        data[pos + i] =
            (data[pos + i] == key[i]) ? '0' : '1';
    }
}

// Calculate CRC at Sender
string calculateCRC(string data, const string &generator)
{
    int n = generator.length();

    // Append n-1 zeros
    string temp = data + string(n - 1, '0');

    // Modulo-2 division
    for (int i = 0; i <= temp.length() - n; i++)
    {
        if (temp[i] == '1')
            XOR(temp, generator, i);
    }

    return temp.substr(temp.length() - n + 1);
}

// Check CRC at Receiver
bool checkCRC(string received, const string &generator)
{
    int n = generator.length();
    string temp = received;

    // Modulo-2 division
    for (int i = 0; i <= temp.length() - n; i++)
    {
        if (temp[i] == '1')
            XOR(temp, generator, i);
    }

    // Check remainder
    for (int i = temp.length() - n + 1; i < temp.length(); i++)
    {
        if (temp[i] == '1')
            return false;
    }

    return true;
}

int main()
{
    int bits;
    string data, generator;
    string received;

    cout << "===== CRC ERROR DETECTION =====\n\n";

    // Input
    cout << "Enter number of bits: ";
    cin >> bits;

    cout << "Enter binary data: ";
    cin >> data;

    cout << "Enter generator polynomial: ";
    cin >> generator;

    // ---------------- SENDER ----------------
    cout << "\n========== SENDER ==========\n";

    cout << "Original Data    : " << data << endl;

    string crc = calculateCRC(data, generator);

    cout << "CRC              : " << crc << endl;

    string transmitted = data + crc;

    cout << "Transmitted Data : " << transmitted << endl;

    // ---------------- RECEIVER ----------------
    cout << "\n========== RECEIVER ==========\n";

    cout << "Enter received message manually: ";
    cin >> received;

    // Validate received data
    for (char c : received)
    {
        if (c != '0' && c != '1')
        {
            cout << "Invalid binary input!\n";
            return 0;
        }
    }

    cout << "Received Data    : " << received << endl;

    if (checkCRC(received, generator))
    {
        cout << "CRC Result       : 000...0\n";
        cout << "Status           : NO ERROR DETECTED\n";
    }
    else
    {
        cout << "Status           : ERROR DETECTED\n";
    }

    return 0;
}