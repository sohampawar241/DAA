#include <iostream>
#include <string>
using namespace std;

// ======================================================
//                         CRC
// ======================================================

void XOR(string &data, string key, int pos)
{
    for (int i = 0; i < key.length(); i++)
    {
        data[pos + i] =
            (data[pos + i] == key[i]) ? '0' : '1';
    }
}

string calculateCRC(string data, string generator)
{
    int n = generator.length();

    string temp = data + string(n - 1, '0');

    for (int i = 0; i <= temp.length() - n; i++)
    {
        if (temp[i] == '1')
            XOR(temp, generator, i);
    }

    return temp.substr(temp.length() - n + 1);
}

bool checkCRC(string received, string generator)
{
    int n = generator.length();

    for (int i = 0; i <= received.length() - n; i++)
    {
        if (received[i] == '1')
            XOR(received, generator, i);
    }

    for (int i = received.length() - n + 1;
         i < received.length(); i++)
    {
        if (received[i] == '1')
            return false;
    }

    return true;
}


string hammingEncode(string data)
{
    string h;

    if (data.length() == 4)
    {
        
        char d1 = data[0];
        char d2 = data[1];
        char d3 = data[2];
        char d4 = data[3];

        char p1 = d1 ^ d2 ^ d4;
        char p2 = d1 ^ d3 ^ d4;
        char p4 = d2 ^ d3 ^ d4;

        h += p1;
        h += p2;
        h += d4;
        h += p4;
        h += d3;
        h += d2;
        h += d1;
    }


    else if (data.length() == 7)
    {
        char d1 = data[0];
        char d2 = data[1];
        char d3 = data[2];
        char d4 = data[3];
        char d5 = data[4];
        char d6 = data[5];
        char d7 = data[6];

        char p1 = d1 ^ d2 ^ d4 ^ d5 ^ d7;
        char p2 = d1 ^ d3 ^ d4 ^ d6 ^ d7;
        char p4 = d2 ^ d3 ^ d4;
        char p8 = d5 ^ d6 ^ d7;

        h += p1;
        h += p2;
        h += d1;
        h += p4;
        h += d2;
        h += d3;
        h += d4;
        h += p8;
        h += d5;
        h += d6;
        h += d7;
    }

    return h;
}


// Find and correct error
string hammingDecode(string h)
{
    int error = 0;

    // --------------------------------------------------
    // 7-bit Hamming Code
    // P1 P2 D1 P4 D2 D3 D4
    // --------------------------------------------------

    if (h.length() == 7)
    {
        int p1 = (h[0] - '0') ^
                 (h[2] - '0') ^
                 (h[4] - '0') ^
                 (h[6] - '0');

        int p2 = (h[1] - '0') ^
                 (h[2] - '0') ^
                 (h[5] - '0') ^
                 (h[6] - '0');

        int p4 = (h[3] - '0') ^
                 (h[4] - '0') ^
                 (h[5] - '0') ^
                 (h[6] - '0');

        error = p1 * 1 + p2 * 2 + p4 * 4;
    }

    // --------------------------------------------------
    // 11-bit Hamming Code
    // P1 P2 D1 P4 D2 D3 D4 P8 D5 D6 D7
    // --------------------------------------------------

    else if (h.length() == 11)
    {
        int p1 = (h[0] - '0') ^
                 (h[2] - '0') ^
                 (h[4] - '0') ^
                 (h[6] - '0') ^
                 (h[8] - '0') ^
                 (h[10] - '0');

        int p2 = (h[1] - '0') ^
                 (h[2] - '0') ^
                 (h[5] - '0') ^
                 (h[6] - '0') ^
                 (h[9] - '0') ^
                 (h[10] - '0');

        int p4 = (h[3] - '0') ^
                 (h[4] - '0') ^
                 (h[5] - '0') ^
                 (h[6] - '0');

        int p8 = (h[7] - '0') ^
                 (h[8] - '0') ^
                 (h[9] - '0') ^
                 (h[10] - '0');

        error = p1 * 1 + p2 * 2 + p4 * 4 + p8 * 8;
    }

    // --------------------------------------------------
    // Correct error
    // --------------------------------------------------

    if (error == 0)
    {
        cout << "No error detected.\n";
    }
    else
    {
        cout << "Error detected at bit: "
             << error << endl;

        // Convert position to array index
        h[error - 1] =
            (h[error - 1] == '0') ? '1' : '0';

        cout << "Error corrected.\n";
    }

    return h;
}


// Extract original data
string getData(string h)
{
    string data = "";

    if (h.length() == 7)
    {
        // Remove positions 1, 2 and 4
        data += h[2];
        data += h[4];
        data += h[5];
        data += h[6];
    }

    else if (h.length() == 11)
    {
        // Remove positions 1, 2, 4 and 8
        data += h[2];
        data += h[4];
        data += h[5];
        data += h[6];
        data += h[8];
        data += h[9];
        data += h[10];
    }

    return data;
}


// ======================================================
//                         MAIN
// ======================================================

int main()
{
    int choice;

    cout << "====================================\n";
    cout << "   ERROR DETECTION & CORRECTION\n";
    cout << "====================================\n";

    cout << "\n1. CRC";
    cout << "\n2. Hamming Code";
    cout << "\n3. Both";

    cout << "\n\nEnter choice: ";
    cin >> choice;


    // ==================================================
    //                         CRC
    // ==================================================

    if (choice == 1 || choice == 3)
    {
        string data, generator, received;

        cout << "\n========== CRC ==========\n";

        cout << "Enter data: ";
        cin >> data;

        cout << "Enter generator: ";
        cin >> generator;

        // Sender
        string crc = calculateCRC(data, generator);
        string transmitted = data + crc;

        cout << "\n--- SENDER ---\n";
        cout << "Data          : " << data << endl;
        cout << "CRC           : " << crc << endl;
        cout << "Transmitted   : " << transmitted << endl;

        // Receiver
        cout << "\n--- RECEIVER ---\n";
        cout << "Enter received data: ";
        cin >> received;

        if (checkCRC(received, generator))
            cout << "No error detected.\n";
        else
            cout << "Error detected.\n";
    }


    // ==================================================
    //                    HAMMING CODE
    // ==================================================

    if (choice == 2 || choice == 3)
    {
        string data, received;

        cout << "\n========== HAMMING CODE ==========\n";

        cout << "Enter 4-bit or 7-bit data: ";
        cin >> data;

        if (data.length() != 4 && data.length() != 7)
        {
            cout << "Only 4-bit or 7-bit data allowed!\n";
            return 0;
        }

        // Sender
        string hamming = hammingEncode(data);

        cout << "\n--- SENDER ---\n";
        cout << "Original Data : " << data << endl;
        cout << "Hamming Code  : " << hamming << endl;

        // Receiver
        cout << "\n--- RECEIVER ---\n";
        cout << "Enter received code: ";
        cin >> received;

        if (received.length() != hamming.length())
        {
            cout << "Invalid code length!\n";
            return 0;
        }

        string corrected = hammingDecode(received);

        cout << "Corrected Code: " << corrected << endl;

        cout << "Original Data : "
             << getData(corrected) << endl;
    }

    return 0;
}