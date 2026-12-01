#include <stdio.h>
int main(int argc, char const *argv[])
{
    int a,b,c;
    printf("enter the first number ");
    scanf("%d",&a);
    printf("enter the second number ");
    scanf("%d",&b);
    printf("enter the third number ");
    scanf("%d",&c);
    if (a>b && a>c)
    {
        printf("first number is greatest among thr given three ");
    }
    else if (b>a && b>c)
    {
        printf("second number is greatest among thr given three");
    }
    else{
        printf("third number is greatest among thr given three");
    }
    
    return 0;
}
