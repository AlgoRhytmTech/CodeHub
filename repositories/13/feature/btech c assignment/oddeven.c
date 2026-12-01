#include <stdio.h>
int main(int argc, char const *argv[])
{
    int a;
    printf("Enter the number: \n");
    scanf("%d",&a);
    if (a%2==0)
    {
        printf("The given number is even");
    }
    else{
        printf("the given number is odd");
    }
    
    return 0;
}
