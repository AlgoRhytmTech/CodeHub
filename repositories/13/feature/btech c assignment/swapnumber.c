#include <stdio.h>
int main(int argc, char const *argv[])
{
    int a;
    int b;
    int c;
    printf("Enter the value of a:");
    scanf("%d",&a);
    printf("Enter the value of b:");
    scanf("%d",&b);
    c=a+b;
    b=c-b;
    a=c-b;
    printf("%d,%d",a,b);
    return 0;
}
