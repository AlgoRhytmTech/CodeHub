#include <stdio.h>
int main(int argc, char const *argv[])
{
    int a;
    printf("Enter the number: ");
    scanf("%d",&a);
    int b=1;
    for (int i = 1; i < a+1; i++)
    {
        b=b*i;
    }
    printf("%d",b);
    return 0;
}
