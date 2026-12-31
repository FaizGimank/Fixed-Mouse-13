// Fixed Mouse 13 engine: grab physical mouse, rotate, re-emit via uinput. Run as ADB shell.
#include <errno.h>
#include <fcntl.h>
#include <linux/uinput.h>
#include <signal.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/ioctl.h>
#include <unistd.h>
#define NAME "FixedMouse13"
#define HAS(a,b) ((a[(b)/8] >> ((b)%8)) & 1)
static volatile sig_atomic_t stop;
static void on_sig(int s){(void)s; stop=1;}
static void rotate(struct input_event *e,int deg){
  if(e->type!=EV_REL || (e->code!=REL_X && e->code!=REL_Y) || !deg) return;
  int x=e->code==REL_X;
  if(deg==180){e->value=-e->value;return;}
  e->code = x?REL_Y:REL_X;
  if((deg==90&&!x)||(deg==270&&x)) e->value=-e->value;
}
static int find_mouse(char *path){
  for(int i=0;i<64;i++){
    unsigned char rel[8]={0},key[96]={0}; char name[128]="";
    sprintf(path,"/dev/input/event%d",i);
    int fd=open(path,O_RDONLY);
    if(fd<0){ if(errno!=ENOENT) printf("%s: %s\n",path,strerror(errno)); continue; }
    ioctl(fd,EVIOCGNAME(sizeof name-1),name);
    ioctl(fd,EVIOCGBIT(EV_REL,sizeof rel),rel);
    ioctl(fd,EVIOCGBIT(EV_KEY,sizeof key),key);
    if(strcmp(name,NAME)&&HAS(rel,REL_X)&&HAS(rel,REL_Y)&&HAS(key,BTN_LEFT)){printf("mouse: %s (%s)\n",path,name);return fd;}
    close(fd);
  }
  return -1;
}
static int make_virtual(void){
  int fd=open("/dev/uinput",O_WRONLY); if(fd<0) return -1;
  int r=ioctl(fd,UI_SET_EVBIT,EV_KEY)|ioctl(fd,UI_SET_EVBIT,EV_REL);
  for(int k=BTN_LEFT;k<=BTN_TASK;k++) r|=ioctl(fd,UI_SET_KEYBIT,k);
  int rels[]={REL_X,REL_Y,REL_WHEEL,REL_HWHEEL,11,12}; // 11,12 = hi-res wheel
  for(int i=0;i<6;i++) r|=ioctl(fd,UI_SET_RELBIT,rels[i]);
  struct uinput_setup s={.id={BUS_USB,0x1209,0x0013,1},.name=NAME};
  r|=ioctl(fd,UI_DEV_SETUP,&s); r|=ioctl(fd,UI_DEV_CREATE);
  if(r){close(fd);return -1;}
  return fd;
}
static int selftest(void){
  int in[][2]={{0,-1},{1,0},{0,1},{-1,0},{3,-4},{0,0}};
  int want[][2]={{1,0},{0,1},{-1,0},{0,-1},{4,3},{0,0}};
  int bad=0;
  for(int i=0;i<6;i++){
    int out[2]={0,0};
    for(int a=0;a<2;a++){struct input_event e={.type=EV_REL,.code=a,.value=in[i][a]};rotate(&e,90);out[e.code]+=e.value;}
    bad+=out[0]!=want[i][0]||out[1]!=want[i][1];
  }
  struct input_event w={.type=EV_REL,.code=REL_WHEEL,.value=1},b={.type=EV_KEY,.code=BTN_LEFT,.value=1};
  rotate(&w,90);rotate(&b,90);
  bad+=w.code!=REL_WHEEL||w.value!=1||b.code!=BTN_LEFT||b.value!=1;
  printf("selftest failures: %d\n",bad); return bad;
}
int main(int argc,char**argv){
  setvbuf(stdout,0,_IONBF,0);
  if(argc>1&&!strcmp(argv[1],"test")) return selftest();
  int probe=argc>1&&!strcmp(argv[1],"probe");
  int seconds=argc>1?atoi(argv[1]):60, deg=argc>2?atoi(argv[2]):90;
  if(!probe&&(seconds<=0||(deg!=0&&deg!=90&&deg!=180&&deg!=270))){puts("usage: fmouse probe | test | SECONDS [0|90|180|270]");return 2;}
  char path[64]; int in=find_mouse(path);
  if(in<0){puts("FAIL: no readable mouse");return 1;}
  int out=make_virtual();
  if(out<0){printf("FAIL: uinput: %s\n",strerror(errno));return 1;}
  puts("uinput: OK");
  struct sigaction sa={.sa_handler=on_sig};
  sigaction(SIGINT,&sa,0);sigaction(SIGTERM,&sa,0);sigaction(SIGHUP,&sa,0);sigaction(SIGALRM,&sa,0);
  sleep(1); // let Android register the device
  if(ioctl(in,EVIOCGRAB,1)){printf("FAIL: grab: %s\n",strerror(errno));return 1;}
  puts("grab: OK");
  if(!probe){
    alarm(seconds); struct input_event e;
    while(!stop && read(in,&e,sizeof e)==sizeof e){
      if(e.type!=EV_SYN&&e.type!=EV_KEY&&e.type!=EV_REL) continue;
      rotate(&e,deg);
      if(write(out,&e,sizeof e)!=sizeof e) break;
    }
  }
  ioctl(in,EVIOCGRAB,0); ioctl(out,UI_DEV_DESTROY); puts("released"); return 0;
}
