
#include <iostream>
#include <string>
using namespace std;

int main()
{
    int h[7], r[7];
    string data, input;

    cout << "HAMMING CODE (7,4)\n";
    cout << "Enter 4 data bits: ";
    cin >> data;

    while (data.length() != 4 ||
           data.find_first_not_of("01") != string::npos)
    {
        cout << "Enter exactly 4 binary bits: ";
        cin >> data;
    }

    // Store data bits
    h[2] = data[0] - '0';
    h[4] = data[1] - '0';
    h[5] = data[2] - '0';
    h[6] = data[3] - '0';

    // Calculate parity bits
    h[0] = h[2] ^ h[4] ^ h[6];
    h[1] = h[2] ^ h[5] ^ h[6];
    h[3] = h[4] ^ h[5] ^ h[6];

    cout << "\nGenerated Hamming Code: ";
    for (int i = 0; i < 7; i++)
        cout << h[i];

    cout << "\nEnter received 7 bits: ";
    cin >> input;

    while (input.length() != 7 ||
           input.find_first_not_of("01") != string::npos)
    {
        cout << "Enter exactly 7 binary bits: ";
        cin >> input;
    }

    // Store received bits
    for (int i = 0; i < 7; i++)
        r[i] = input[i] - '0';

    // Check parity bits
    int p1 = r[0] ^ r[2] ^ r[4] ^ r[6];
    int p2 = r[1] ^ r[2] ^ r[5] ^ r[6];
    int p4 = r[3] ^ r[4] ^ r[5] ^ r[6];

    int error = p1 + (p2 * 2) + (p4 * 4);

    cout << "\nReceived Code: " << input << endl;

    if (error == 0)
    {
        cout << "No error detected.\n";
    }
    else
    {
        cout << "Error detected at position: "
             << error << endl;

        r[error - 1] = r[error - 1] ^ 1;

        cout << "Corrected Hamming Code: ";

        for (int i = 0; i < 7; i++)
            cout << r[i];

        cout << endl;
    }

    return 0;
}
