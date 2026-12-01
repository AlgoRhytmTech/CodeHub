#include <stdio.h>
int main(){

    int x=45;
    int *p;
    p=&x;
    printf("The address of x is : %u\n",p);
    printf("The value of x is %d",*p);
    return 0;
    
}