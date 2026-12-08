
#include <iostream>
#include <string>
using namespace std;

// Check whether input contains only 0 and 1
bool isBinary(string s)
{
    if (s.empty())
        return false;

    for (char c : s)
    {
        if (c != '0' && c != '1')
            return false;
    }

    return true;
}

// Perform modulo-2 division
string divideCRC(string data, string poly)
{
    string temp = data;

    for (int i = 0; i <= (int)temp.length() - (int)poly.length(); i++)
    {
        if (temp[i] == '1')
        {
            for (int j = 0; j < (int)poly.length(); j++)
            {
                if (temp[i + j] == poly[j])
                    temp[i + j] = '0';
                else
                    temp[i + j] = '1';
            }
        }
    }

    return temp.substr(temp.length() - poly.length() + 1);
}

// Check whether remainder is zero
bool isZero(string rem)
{
    for (char c : rem)
    {
        if (c == '1')
            return false;
    }

    return true;
}

int main()
{
    string data, poly, appendedData;
    string crc, transmittedData, receivedData;
    string receiverRemainder;

    cout << "====================================\n";
    cout << "           CRC ERROR DETECTION\n";
    cout << "====================================\n";

    // Transmitter side
    cout << "\nEnter binary data: ";
    cin >> data;

    while (!isBinary(data))
    {
        cout << "Invalid input! Enter only 0 and 1: ";
        cin >> data;
    }

    cout << "Enter generator polynomial: ";
    cin >> poly;

    while (!isBinary(poly) || poly.length() < 2 ||
           poly[0] != '1' || poly.back() != '1')
    {
        cout << "Invalid polynomial! Enter a valid polynomial: ";
        cin >> poly;
    }

    int crcLength = poly.length() - 1;

    appendedData = data + string(crcLength, '0');

    crc = divideCRC(appendedData, poly);

    transmittedData = data + crc;

    cout << "\n========== TRANSMITTER SIDE ==========\n";
    cout << "Original Data          : " << data << endl;
    cout << "Generator Polynomial : " << poly << endl;
    cout << "CRC Length               : " << crcLength << endl;
    cout << "Appended Data             : " << appendedData << endl;
    cout << "CRC Remainder              : " << crc << endl;
    cout << "Transmitted Data        : " << transmittedData << endl;

    // Receiver side
    cout << "\n========== RECEIVER SIDE =============\n";
    cout << "Enter received data (copy transmitted data): ";
    cin >> receivedData;

    while (!isBinary(receivedData) ||
           receivedData.length() < poly.length() - 1)
    {
        cout << "Invalid input! Enter a valid binary frame: ";
        cin >> receivedData;
    }

    receiverRemainder = divideCRC(receivedData, poly);

    cout << "\nReceived Data          : " << receivedData << endl;
    cout << "Generator Polynomial : " << poly << endl;
    cout << "Receiver Remainder         : " << receiverRemainder << endl;

    if (isZero(receiverRemainder))
    {
        cout << "\nSTATUS: NO ERROR DETECTED\n";
        cout << "The received data is error-free.\n";
    }
    else
    {
        cout << "\nSTATUS: ERROR DETECTED\n";
        cout << "The received data contains an error.\n";
    }

    cout << "\n====================================\n";
    cout << "         PROGRAM COMPLETED\n";
    cout << "====================================\n";

    return 0;
}
