#include<iostream>
#include<string>
using namespace std;

int choice;
string inputbin;

void unipolarNRZ();
void polarNRZI();
void polarNRZL();
void bipolar();
void manchester();
void diffmanchester();


void unipolarNRZ(){
    cout<<"Unipolar NRZ: \nInput Bits: "<<inputbin<<endl;
    
    cout<<"Output Signal: \n";
    cout << "+V |";
    for(char bit : inputbin)
    {
        if(bit == '1')
            cout << "__";
        else
            cout << "  ";
    }
    cout << endl;


    cout << "0V |";
    for(char bit : inputbin)
    {
        if(bit == '0')
            cout << "__";
        else
            cout << "  ";
    }
    cout << endl;
};

void polarNRZL(){

    cout<<"Polar NRZ-L: \nInput Bits: "<<inputbin<<endl;
    
    cout<<"Output Signal: \n";
    cout << "+V |";
    for(char bit : inputbin)
    {
        if(bit == '1')
            cout << "__";
        else
            cout << "  ";
    }
    cout << endl;

    cout << " 0 |"<<endl;

    cout << "-V |";
    for(char bit : inputbin)
    {
        if(bit == '0')
            cout << "__";
        else
            cout << "  ";
    }
    cout << endl;

}

void polarNRZI(){
        cout<<"Polar NRZ-I: \nInput Bits: "<<inputbin<<endl;
        cout<<"Output Signal: \n";

        bool level = true;

        cout << "+V |";
        for(char bit : inputbin){
            if(bit == '0' && level == true) {
                cout << "__";
            }
            else if(bit == '0' && level == false) {
                cout << "  ";
            }
//
            else if(bit == '1' && level == true) {
                cout << "  ";
                level = false;
            }
            else if(bit == '1' && level == false) {
                cout << "__";
                level = true;
            }
    }
    cout << endl;

    cout << " 0 |"<<endl;

    level = true;
    cout << "-V |";
       for(char bit : inputbin){
        if(bit == '0' && level == true) {
            cout << "  ";
        }
        else if(bit == '0' && level == false) {
            cout << "__";
        }
        else if(bit == '1' && level == true) {
            cout << "__";
            level = false;
        }
        else if(bit == '1' && level == false) {
            cout << "  ";
            level = true;
        }
    }
    cout << endl;

}

void bipolar(){
    cout<<"Bipolar Encoding: \nInput Bits: "<<inputbin<<endl;
    cout<<"Output Signal: \n";

    bool positive = true;

    cout << "+V |";
    for(char bit : inputbin){
        if(bit == '1'){
            cout << (positive ? "__" : "  ");
            positive = !positive;
        }
        else{
            cout << "  ";
        }
    }
    cout << endl;

    cout << " 0 | ";
        for(char bit : inputbin){
        if(bit == '0'){
            cout << "__";
        }
        else{
            cout << "  ";
        }
    }
    cout<< endl;

    positive = true;
    cout << "-V |";
    for(char bit : inputbin){
        if(bit == '1'){
            cout << (positive ? "  " : "__");
            positive = !positive;
        }
        else{
            cout << "  ";
        }
    }
    cout << endl;

}

void manchester(){
    cout<<"Manchester Encoding: \nInput Bits: "<<inputbin<<endl;
    cout<<"Output Signal: \n";

    cout << "+V |";
    for(char bit : inputbin){
        if(bit == '1') cout << "__  ";
        else cout << "  __";
    }
    cout << endl;

    cout << " 0 |" << endl;

    cout << "-V |";
    for(char bit : inputbin){
        if(bit == '1') cout << "  __";
        else cout << "__  ";
    }
    cout << endl;

}

void diffmanchester(){
    cout<<"Differential Manchester Encoding: \nInput Bits: "<<inputbin<<endl;
    cout<<"Output Signal: \n";

    bool upperHalf = true; // starting level is +V for the first half-bit

    cout << "+V |";
    for(char bit : inputbin){
        if(bit == '0') upperHalf = !upperHalf; // 0: transition at the start
        cout << (upperHalf ? "__" : "  ");
        upperHalf = !upperHalf; // always transition in the middle
    }
    cout << endl;

    cout << " 0 |" << endl;

    upperHalf = true;
    cout << "-V |";
    for(char bit : inputbin){
        if(bit == '0') upperHalf = !upperHalf;
        cout << (upperHalf ? "  " : "__");
        upperHalf = !upperHalf;
    }
    cout << endl;

}


int main(){


    while (choice!=7)
    {
    cout<<"\n\t\t**Menu**\n";
    cout<<"1. Unipolar NRZ\n";
    cout<<"2. Polar NRZ-I\n";
    cout<<"3. Polar NRZ-L\n";
    cout<<"4. Bipolar Encoding\n";
    cout<<"5. Manchester Encoding\n";
    cout<<"6. Differential Manchester Encoding\n";
    cout<<"7. Exit\n";

    cout<<"Enter Choice: ";
    cin>>choice;

    cout<<"Enter Binary String: ";
    cin>>inputbin;
    
    switch (choice)
    {
    case 1:
        unipolarNRZ();
        break;
    
    case 2:
        polarNRZI();
        break;

    case 3:
        polarNRZL();
        break;
    
    case 4:
        bipolar();
        break;

           
    case 5:
        manchester();
        break;

    case 6:
        diffmanchester();
        break;

    case 7:
        exit(0);

    default:
        cout<<"Enter valid choice\n";
        break;
    
    }
    }
}