################################################################################
# Automatically-generated file. Do not edit!
################################################################################

# Add inputs and outputs from these tool invocations to the build variables 
CPP_SRCS += \
../src/db/DBManager.cpp \
../src/db/ErrorInfo.cpp \
../src/db/OrderInfo.cpp \
../src/db/SysInfo.cpp \
../src/db/TradeUnitInfo.cpp \
../src/db/WarningInfo.cpp \
../src/db/fixserverinfo.cpp 

OBJS += \
./src/db/DBManager.o \
./src/db/ErrorInfo.o \
./src/db/OrderInfo.o \
./src/db/SysInfo.o \
./src/db/TradeUnitInfo.o \
./src/db/WarningInfo.o \
./src/db/fixserverinfo.o 

CPP_DEPS += \
./src/db/DBManager.d \
./src/db/ErrorInfo.d \
./src/db/OrderInfo.d \
./src/db/SysInfo.d \
./src/db/TradeUnitInfo.d \
./src/db/WarningInfo.d \
./src/db/fixserverinfo.d 


# Each subdirectory must supply rules for building sources it contributes
src/db/%.o: ../src/db/%.cpp
	@echo 'Building file: $<'
	@echo 'Invoking: Cygwin C++ Compiler'
	g++ -O0 -g3 -Wall -c -fmessage-length=0 -MMD -MP -MF"$(@:%.o=%.d)" -MT"$(@)" -o "$@" "$<"
	@echo 'Finished building: $<'
	@echo ' '


