#include <iostream>
#include <string>
#include <vector>
using namespace std;
const int W = 6;

int getRow(int level)
{
    if (level == 1)
        return 0;
    if (level == 0)
        return 2;
    return 4;
}

void drawWave(string title, string bits,
            vector<int> samples, int samplesPerBit)
{
    int width = W / samplesPerBit;
    int n = samples.size();
    int cols = n * width + 1;

    string line[5];

    for (int i = 0; i < 5; i++)
        line[i] = string(cols, ' ');

    // Draw horizontal lines
    for (int i = 0; i < n; i++)
    {
        int row = getRow(samples[i]);
        int start = i * width;
        int end = (i + 1) * width;

        for (int j = start; j <= end; j++)
            line[row][j] = '-';
    }

    // Draw vertical lines
    for (int i = 1; i < n; i++)
    {
        int x = i * width;
        int r1 = getRow(samples[i - 1]);
        int r2 = getRow(samples[i]);

        if (r1 != r2)
        {
            int small = r1;
            int big = r2;

            if (r1 > r2)
            {
                small = r2;
                big = r1;
            }

            for (int j = small; j <= big; j++)
                line[j][x] = '|';

            line[r1][x] = '+';
            line[r2][x] = '+';
        }
    }

    cout << "\n========== " << title << " ==========\n\n";

    cout << "+V  |" << line[0] << endl;
    cout << "    |" << line[1] << endl;
    cout << "0V  |" << line[2] << endl;
    cout << "    |" << line[3] << endl;
    cout << "-V  |" << line[4] << endl;

    cout << "    ";

    for (int i = 0; i <= bits.length(); i++)
    {
        cout << "|";

        if (i < bits.length())
            cout << "     ";
    }

    cout << "\nBits ";

    for (int i = 0; i < bits.length(); i++)
        cout << "  " << bits[i] << "   ";

    cout << endl;
}

// 1. Unipolar NRZ
void unipolarNRZ(string bits)
{
    vector<int> s;

    for (char b : bits)
    {
        if (b == '1')
            s.push_back(1);
        else
            s.push_back(0);
    }

    drawWave("UNIPOLAR NRZ", bits, s, 1);
}

// 2. Polar NRZ-L
void polarNRZL(string bits)
{
    vector<int> s;

    for (char b : bits)
    {
        if (b == '0')
            s.push_back(1);
        else
            s.push_back(-1);
    }

    drawWave("POLAR NRZ-L", bits, s, 1);
}

// 3. Polar NRZ-I
void polarNRZI(string bits)
{
    vector<int> s;
    int level = -1;

    for (char b : bits)
    {
        if (b == '1')
            level = -level;

        s.push_back(level);
    }

    drawWave("POLAR NRZ-I", bits, s, 1);
}

// 4. NRZ
void NRZ(string bits)
{
    unipolarNRZ(bits);
}

// 5. NRZ Inverted
void NRZInverted(string bits)
{
    vector<int> s;
    int level = 0;

    for (char b : bits)
    {
        if (b == '1')
            level = 1 - level;

        s.push_back(level);
    }

    drawWave("NRZ INVERTED", bits, s, 1);
}

// 6. Bipolar AMI
void bipolarAMI(string bits)
{
    vector<int> s;
    int last = -1;

    for (char b : bits)
    {
        if (b == '1')
        {
            last = -last;
            s.push_back(last);
        }
        else
        {
            s.push_back(0);
        }
    }

    drawWave("BIPOLAR AMI", bits, s, 1);
}

// 7. Manchester
void manchester(string bits)
{
    vector<int> s;

    for (char b : bits)
    {
        if (b == '0')
        {
            s.push_back(-1);
            s.push_back(1);
        }
        else
        {
            s.push_back(1);
            s.push_back(-1);
        }
    }

    drawWave("MANCHESTER", bits, s, 2);
}

// 8. Differential Manchester
void differentialManchester(string bits)
{
    vector<int> s;
    int level = 1;

    for (char b : bits)
    {
        if (b == '0')
            level = -level;

        s.push_back(level);

        level = -level;
        s.push_back(level);
    }

    drawWave("DIFFERENTIAL MANCHESTER", bits, s, 2);
}

int main()
{
    int choice;
    string bits;

    do
    {
        cout << "\n\n====== LINE ENCODING MENU ======\n";
        cout << "1. Unipolar NRZ\n";
        cout << "2. Polar NRZ-L\n";
        cout << "3. Polar NRZ-I\n";
        cout << "4. NRZ\n";
        cout << "5. NRZ Inverted\n";
        cout << "6. Bipolar AMI\n";
        cout << "7. Manchester\n";
        cout << "8. Differential Manchester\n";
        cout << "9. Exit\n";

        cout << "Enter your choice: ";
        cin >> choice;

        if (choice >= 1 && choice <= 8)
        {
            cout << "Enter binary data: ";
            cin >> bits;

            bool valid = true;

            for (char b : bits)
            {
                if (b != '0' && b != '1')
                    valid = false;
            }

            if (!valid || bits.empty())
            {
                cout << "Invalid input! Use only 0 and 1.\n";
                continue;
            }
        }

        switch (choice)
        {
            case 1:
                unipolarNRZ(bits);
                break;

            case 2:
                polarNRZL(bits);
                break;

            case 3:
                polarNRZI(bits);
                break;

            case 4:
                NRZ(bits);
                break;

            case 5:
                NRZInverted(bits);
                break;

            case 6:
                bipolarAMI(bits);
                break;

            case 7:
                manchester(bits);
                break;

            case 8:
                differentialManchester(bits);
                break;

            case 9:
                cout << "Program ended.\n";
                break;

            default:
                cout << "Invalid choice!\n";
        }

    } while (choice != 9);

    return 0;
}
