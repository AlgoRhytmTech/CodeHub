#include <stdio.h>
int main(int argc, char const *argv[])
{
    int a,b;
    a=0;
    printf("enter the number: ");
    scanf("%d",&b);
    for (int i = 0; i < b+1; i++)
    {
        a=a+i;
    }
    printf("%d",a);
    return 0;
}
