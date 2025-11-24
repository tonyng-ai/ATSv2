
#ifdef _WIN32
#define _CRT_SECURE_NO_WARNINGS
#include <iterator>

#include <iostream>
#include <asio.hpp>
#include <Windows.h> //9/20 by Tony
#include <asio/write.hpp>
#include <asio/read.hpp>
#include <asio/ip/tcp.hpp>
#else
#include <sys/socket.h>
#include <netinet/in.h>
#include <arpa/inet.h>
#include <netdb.h>
#include <unistd.h> /* close */
#endif

#include <stdio.h>
#include <sys/types.h>
#include <fcntl.h>

#include <thread>
#include <string>

#include "Logger.h"
#include "server/cppinterface.h"
#include "ATSL2.h"
#include "Const.h"
#include "db/SysInfo.h"
#include "ats/proc/ATSV1Trigger.h"
#include "ats/proc/Cmd.h"

#define SERVER_PORT 19713

#ifdef _WIN32
using asio::ip::tcp;
#endif


extern ATS::ATSL2  _atsL2_;
extern ATS::util::IClient * _atsL1_;
extern std::mutex 		atsL2_main_lock;
extern std::condition_variable atsL2_main_cv;
extern std::int32_t _atsID_;
extern std::int32_t _SysID_;
extern ATS::Logger	* _log_;


// ---------------- Thread for trigger server (cmd from DB) --------------------
char triggerIP[100];
int  triggerPort;
#ifdef _WIN32
asio::io_service trigger_io_service;
#else
int triggerSocketID;
struct sockaddr_in tservaddr;

bool triggerSock()
{
    // socket create and verification
    triggerSocketID = socket(AF_INET, SOCK_STREAM, 0);
    if (triggerSocketID == -1) {
        printf("socket creation failed...\n");
        return false;
    }
    bzero(&tservaddr, sizeof(tservaddr));

    // assign IP, PORT
    tservaddr.sin_family = AF_INET;
    tservaddr.sin_addr.s_addr = htonl(INADDR_ANY);
    tservaddr.sin_port = htons(triggerPort);

    // Binding newly created socket to given IP and verification
    if ((bind(triggerSocketID, (struct sockaddr *)&tservaddr, sizeof(tservaddr))) != 0) {
        printf("socket bind failed...\n");
        return false;
    }

    // Now server is ready to listen and verification
    if ((listen(triggerSocketID, 5)) != 0) {
        printf("Listen failed...\n");
        return false;
    }
   return true;
}
#endif

void triggerServer()
{
#ifdef _WIN32

	tcp::acceptor acceptor(trigger_io_service, tcp::endpoint(tcp::v4(), (short)triggerPort) );
    std::int32_t triggerid = 0;
    char buff[256];
	while (true) {
	    tcp::socket socket(trigger_io_service);
		//waiting for connection
		//printf("trigger server waiting for connection...\n");
		acceptor.accept(socket);
	    asio::streambuf buf;
		asio::error_code error;
		int loc = 0;
		bool go = true;
		while (go) {
			asio::read(socket, buf, asio::transfer_at_least(1), error);
			if (error && error != asio::error::eof) {
				break;
			}
			else {
				using asio::buffers_begin;
				auto bufs = buf.data();

				std::istream is(&buf);
				size_t n = buf.size();
				//printf("get trigger!! size %u\n",n);
				if (loc+n < 128) {
					is.read(buff+loc, n);
					loc = loc+n;

					if (buff[0] == loc) {
						ATS::ATSV1Trigger* trigger = new ATS::ATSV1Trigger();
						trigger->_triggerID = triggerid;
						buff[loc] = '\0';
						std::string data{ buff + 1 };
						trigger->_trigger_str = data;
						_atsL2_._dm.postTask((ATS::Cmd*)trigger);

						triggerid++;
						go = false;
					}
				}
			}
		}

	}
#else
	int connfd,len;
	struct sockaddr_in cli;
    char buff[256];
    std::int32_t triggerid = 0;
	while (true) {
		if (triggerSock()) {

			while (true) {
				len = sizeof(cli);
				connfd = accept(triggerSocketID, (struct sockaddr *)&cli, (socklen_t *)&len);
				if (connfd < 0) {
					printf("server accept failed...\n");
					exit(0);
				}
		        fcntl(connfd, F_SETFL, O_NONBLOCK); // Change the socket into non-blocking state

			    int n=0,m;
		        bzero(buff, 256);
			    for (int i=0;i<50;i++) {
			        m = read(connfd, buff+n, 256-n);
			        if (m>0) {
			        	n = n+m;
			        	if (n==buff[0]) {
			        		// get full command
			        		ATS::ATSV1Trigger * trigger = new ATS::ATSV1Trigger();
			        		trigger->_triggerID = triggerid;
			        		buff[n]='\0';
			        		std::string data{buff+1};
			        		trigger->_trigger_str = data;
			        		_atsL2_._dm.postTask((ATS::Cmd *)trigger);

			        		triggerid++;
			        		break;
			        	}
			        }
			        usleep(1000);
			    }
			    close(connfd);
			}
		}
		else {
			//  socket fail
			printf("trigger server socket fail!!!");
		}
	}
    //  close the socket
    close(triggerSocketID);
#endif
}
// ---------------- Thread for trigger server (cmd from DB) --------------------


// ------------------------ Thread for ATS2 Layer2 --------------------------
// This thread initialize Layer2 and start thread pool for Layer2 
void atsL2ProcessTaskQueue()
{
	  // here process task queue
	  while (true) {
		  if (_atsL2_._dm.processTask()==false) {
			  // not task in queue
#ifdef _WIN32
			  Sleep(1);
#else
			  usleep(100);
#endif
		  }
	  }
}
void atsL2_main ()
{
	// wait until atsL1 ready
    {
	std::unique_lock<std::mutex> lck(atsL2_main_lock);
	atsL2_main_cv.wait(lck);
    }
    // initialize atsL1
    _atsL2_.init_atsL1();

    // init L2 services
    ATS::SysInfo sinfo = _atsL2_._dbm.querySysInfo(_atsID_);
    if (sinfo.isNull()) {
    	// error
    	_log_->error("Cannot find system configuration! Running in ATSV2 mode only.");
    	atsL2ProcessTaskQueue();
    }
    else {
		char buf[1024];
    	  sprintf(buf,"ATS Layer 2: %d Trigger server at: %d",_SysID_,sinfo._triggerPort);
    	  _log_->info(buf);
    	  std::thread thread2 = std::thread(triggerServer);
    	  strcpy(triggerIP,sinfo._triggerIP.c_str());
    	  triggerPort = sinfo._triggerPort;
    	  atsL2ProcessTaskQueue();
    	  thread2.join(	);
    }
}
// ------------------------ Thread for ATS2 Layer2 --------------------------


// ---------------- Thread to poll and process messages sent by Layer1 --------------------
void getMessage ()  //  message process
{
    while (true) {
	ATS::util::Msg * msg =  (ATS::util::Msg *)_atsL1_->pollMsg(); // thread is blocked if no msg in queue
	try {
		//printf("GET MESSAGE TYPE: %d\n",msg->getMsgType());
		_atsL2_._dm.processATSL1MSG(msg);
	} catch (...) {
		_log_->error("Error in process ATS L1 Message!");
	}
	}
}
// ---------------- Thread to poll and process messages sent by Layer1 --------------------



// --------------------- TCP socket to Layer1 -----------------------------
char atsIP[100];
int  atsPort;

#ifdef _WIN32
asio::io_service tcpl1_io_service;
tcp::socket * tcpl1_socket = NULL;
#else
int tcpSocketID;
struct sockaddr_in localAddr, servAddr;
struct hostent *h;
#endif

bool connect() {
#ifdef _WIN32
	if (tcpl1_socket!=NULL) {
		try {
			tcpl1_socket->close();
		} catch (...)
		{
		}
		free(tcpl1_socket);
		tcpl1_socket = NULL;
	}
	try {
		tcpl1_socket = new tcp::socket(tcpl1_io_service);

		tcpl1_socket->connect(tcp::endpoint(asio::ip::address::from_string(atsIP), atsPort));
	} catch (...)
	{
		return false;
	}
#else
  int rc;
  h = gethostbyname(atsIP);
  if(h==NULL) {
    printf("unknown host '%s'\n",atsIP);
    return false;
  }

  servAddr.sin_family = h->h_addrtype;
  memcpy((char *) &servAddr.sin_addr.s_addr, h->h_addr_list[0], h->h_length);
  servAddr.sin_port = htons(atsPort);

  /* create socket */
  tcpSocketID = socket(AF_INET, SOCK_STREAM, 0);
  if(tcpSocketID<0) {
    perror("cannot open socket ");
    return false;
  }

  /* bind any port number */
  localAddr.sin_family = AF_INET;
  localAddr.sin_addr.s_addr = htonl(INADDR_ANY);
  localAddr.sin_port = htons(0);

  rc = bind(tcpSocketID, (struct sockaddr *) &localAddr, sizeof(localAddr));
  if(rc<0) {
    perror("error ");
    return false;
  }

  /* connect to server */
  rc = connect(tcpSocketID, (struct sockaddr *) &servAddr, sizeof(servAddr));
  if(rc<0) {
    perror("cannot connect ");
    return false;
  }
#endif
  return true;
}

bool sendAtsData(std::uint8_t * data, int datalen)
{
#ifdef _WIN32
    asio::error_code error;
	printf("write to atsL1 size %d\n", datalen);
    asio::write( *tcpl1_socket, asio::buffer(data,datalen), error );
    if( error ) {
        exit(1);
   }
#else
    int rc;
    rc = send(tcpSocketID, data, datalen, 0);
//printf("Send data %d bytes return : %d\n",datalen,rc);
    if(rc<0) {
      perror("cannot send data ");
      close(tcpSocketID);
      exit(1);

    }
#endif
    return true;
}

void readFromLayer1()
{
	  int rc;
	  do {
	     if (connect()) {
	printf("connected..........\n");
		  do {
		      if (_atsL1_->initClient(_atsID_,_SysID_)==false) {
			    printf("cannot init client\n");
#ifdef _WIN32
				Sleep(3000);
#else
				sleep(3);
#endif
			  }

		      char buf[4096];
#ifdef _WIN32
		      asio::streambuf receive_buffer;
			  std::istream is(&receive_buffer);
#endif

		      while (true) {
#ifdef _WIN32
		    	    asio::error_code error;
		    	    asio::read(*tcpl1_socket, receive_buffer,asio::transfer_at_least(1),  error);
		    	    if( error && error != asio::error::eof ) {
		    	        rc=-1;
		    	    }
		    	    else {
		    	    	using asio::buffers_begin;
		    	    	auto bufs = receive_buffer.data();
		    	    	if (receive_buffer.size()>4000) {
		    	    		rc=4000;
							is.read(buf, rc);
		    	    	}
		    	    	else {
		    	    		rc=(int)receive_buffer.size();
							is.read(buf, rc);
						}
		    	    }

#else
		    	  rc = recv(tcpSocketID,buf,4096,0);
#endif
				  if (rc<1) {
					printf("lost connect\n");
					break;
				  }
				  	 //printf("receive data len %d\n",rc);
					_atsL1_->readProcess((unsigned char *)buf,rc);
				}
				_atsL1_->lost_ats();
				while (!connect()) {
#ifdef _WIN32
					Sleep(1000);
#else
					sleep(1);
#endif
				}
		   } while (true);
	      }
#ifdef _WIN32
		 Sleep(2000);
		 printf("connect to L1 failed.\n");
#else
		 sleep(2);
#endif
	  } while (true);

}


// --------------------- TCP socket to Layer1 -----------------------------

// ------------------ Other part entry ------------------------------------
void otherPart()
{
	_atsL2_._dbm.initDB(_SysID_);
}
// ------------------ Other part entry ------------------------------------


// ------------------ Program main entry ------------------------------------
char * getOption(int argc, char *argv[], const char * key) {
	size_t keylen = strlen(key);
	for (int i=1; i<argc;i++) {
		if (strlen(argv[i])>keylen && strncmp(argv[i],key,keylen)==0) {
			if (argv[i][keylen]=='=')
				return argv[i]+keylen+1;
		}
	}
	return NULL;
}

int main (int argc, char *argv[]) {

  char *opt;

	if (argc==2 && strchr(argv[1],'=')==NULL) {
		// debug mode
		strcpy(atsIP,argv[1]);
		atsPort = SERVER_PORT;
		_atsID_ = 1;
		_SysID_ = 50;

	}
	else {
		opt = getOption(argc,argv,"atsL1.server");
		if (opt==NULL) {
			printf("Missing atsL1.server\n");
			return 1;
		}
		// IP to connect ATS layer 1
		strcpy(atsIP,opt);
		opt = getOption(argc,argv,"atsL1.port");
		if (opt==NULL) {
			atsPort = SERVER_PORT;
			printf("Default: atsL2.port=%d\n",SERVER_PORT);
		}
		else
			atsPort = atoi(opt);

		opt = getOption(argc,argv,"atsL1.id");
		if (opt==NULL) {
			printf("Missing atsL1.id\n");
			return 2;
		}
		_atsID_ = atoi(opt);
		opt = getOption(argc,argv,"atsL2.id");
		if (opt==NULL) {
			printf("Missing atsL2.id\n");
			return 4;
		}
		_SysID_ = atoi(opt);
	}

  // setup logger (TODO)
  _log_ = new ATS::Logger();

  char buf[1024];
  sprintf(buf,"ATS Layer 2: %d --- ATS Layer 1: %d",_SysID_,_atsID_);
  _log_->info(buf);
  // connect to ATS layer 1
  _atsL1_ = new ATS::util::IClient{_SysID_,_atsID_};

  // start thread for ATS layer 2
  std::thread thread = std::thread(atsL2_main);
  // start thread for message queue process (from ATS layer 1)
  std::thread thread1 = std::thread(getMessage);
  // start thread for other part
  std::thread thread2 = std::thread(otherPart);

  // main trhead is used to read tcp connection from ATS layer 1
  readFromLayer1();

  // --- normally won't get here -----

  thread2.join();
  thread1.join();
  thread.join();

return 0;

}

