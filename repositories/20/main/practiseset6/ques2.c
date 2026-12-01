#include <stdio.h>
int add(int i );
int main(){
    int i=89;
    printf("Address id %u\n",&i);
    add(i);
}
int add(int i){
    printf("Address is %u",&i);
}