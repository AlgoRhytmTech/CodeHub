#include <stdio.h>
int main(){
    int z=78;
    int *p;
    p=&z;
    int **pp;
    pp=&p;
    printf("The value is %d",**pp);
    return 0;
}