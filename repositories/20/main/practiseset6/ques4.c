#include <stdio.h>
int sum(int *x,int *y);
float avg(int *x,int *y);
int main(){
    int a,b;
    printf("Enter the value of a: ");
    scanf("%d",&a);
    printf("Enter the value of a: ");
    scanf("%d",&b);
    printf("The sum and the average  of the given value is %d and %f",sum(&a,&b),avg(&a,&b));
    return 0;
}
int sum(int *x,int *y){
    int sum=*x+*y;
    return sum;
}
float avg(int *x,int *y){
    float avg=(float)(*x+*y)/2;
    return avg;
}
