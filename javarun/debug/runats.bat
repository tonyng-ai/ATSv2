start /b D:\jdk-14.0.1\bin\java -cp ..\bin com.xcompany.log.LogMain 19713 atsv2.log gui

pause


start /b D:\jdk-14.0.1\bin\java -cp ..\bin com.xcompany.fixclient.FixC data.dir=fixc.data self.id=60 sys.ip=local sys.port=19713 log.ip=local log.port=19713 

D:\jdk-14.0.1\bin\java -cp ..\bin com.xcompany.ats.Main data.dir=atsL1.data sys.id=1 sys.ip=local sys.port=19713 log.ip=local log.port=19713 

pause