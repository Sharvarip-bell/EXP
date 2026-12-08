
#include <iostream>
#include <string>
using namespace std;

int main()
{
    string data, received;
    int h[12] = {0};

    cout << "========== HAMMING CODE (11,7) ==========\n";
    cout << "Enter 7 data bits: ";
    cin >> data;

    if (data.length() != 7)
    {
        cout << "Error: Enter exactly 7 bits.\n";
        return 0;
    }

    for (char bit : data)
    {
        if (bit != '0' && bit != '1')
        {
            cout << "Error: Only 0 and 1 are allowed.\n";
            return 0;
        }
    }

    // Place data bits
    int j = 0;

    for (int i = 1; i <= 11; i++)
    {
        if (i != 1 && i != 2 && i != 4 && i != 8)
            h[i] = data[j++] - '0';
    }

    // Calculate parity bits
    h[1] = h[3] ^ h[5] ^ h[7] ^ h[9] ^ h[11];
    h[2] = h[3] ^ h[6] ^ h[7] ^ h[10] ^ h[11];
    h[4] = h[5] ^ h[6] ^ h[7];
    h[8] = h[9] ^ h[10] ^ h[11];

    cout << "\nTransmitted Hamming code: ";

    for (int i = 1; i <= 11; i++)
        cout << h[i];

    cout << endl;

    cout << "\nEnter received 11-bit code: ";
    cin >> received;

    if (received.length() != 11)
    {
        cout << "Error: Enter exactly 11 bits.\n";
        return 0;
    }

    for (char bit : received)
    {
        if (bit != '0' && bit != '1')
        {
            cout << "Error: Only 0 and 1 are allowed.\n";
            return 0;
        }
    }

    for (int i = 1; i <= 11; i++)
        h[i] = received[i - 1] - '0';

    // Calculate syndrome bits
    int s1 = h[1] ^ h[3] ^ h[5] ^ h[7] ^ h[9] ^ h[11];
    int s2 = h[2] ^ h[3] ^ h[6] ^ h[7] ^ h[10] ^ h[11];
    int s4 = h[4] ^ h[5] ^ h[6] ^ h[7];
    int s8 = h[8] ^ h[9] ^ h[10] ^ h[11];

    int errorPosition = s1 + (s2 * 2) + (s4 * 4) + (s8 * 8);

    cout << "\n========== RECEIVER SIDE ==========\n";

    if (errorPosition == 0)
    {
        cout << "No error detected.\n";
    }
    else if (errorPosition <= 11)
    {
        cout << "Error detected at position: "
             << errorPosition << endl;

        h[errorPosition] ^= 1;

        cout << "Corrected code: ";

        for (int i = 1; i <= 11; i++)
            cout << h[i];

        cout << endl;
    }
    else
    {
        cout << "Invalid syndrome. Error cannot be corrected reliably.\n";
        return 0;
    }

    cout << "Recovered data bits: ";

    for (int i = 1; i <= 11; i++)
    {
        if (i != 1 && i != 2 && i != 4 && i != 8)
            cout << h[i];
    }

    cout << endl;

    return 0;
}
