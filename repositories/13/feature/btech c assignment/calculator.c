#include <stdio.h>
int main(int argc, char const *argv[])
{
    int a,b,c;
    printf("Enter the first number: ");
    scanf("%d",&a);
    printf("Enter the second number: ");
    scanf("%d",&b);
    printf("write 1  for add, 2 for sunstract, 3 for multiply, 4 for divide\n");
    scanf("%d",&c);    
    switch (c)
    {
    case 1  :
        printf("%d",a+b);
        break;
    case 2 :
        printf("%d",a-b);
        break;
    case 3:
        printf("%d",a*b);
        break;
    case 4:    
        printf("%d",a/b);
    default:
        break;
    }
    return 0;
}
