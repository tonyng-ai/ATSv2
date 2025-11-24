################################################################################
# Automatically-generated file. Do not edit!
################################################################################

# Add inputs and outputs from these tool invocations to the build variables 
CPP_SRCS += \
../src/ats/Manager.cpp \
../src/ats/Order.cpp \
../src/ats/TradeUnit.cpp 

OBJS += \
./src/ats/Manager.o \
./src/ats/Order.o \
./src/ats/TradeUnit.o 

CPP_DEPS += \
./src/ats/Manager.d \
./src/ats/Order.d \
./src/ats/TradeUnit.d 


# Each subdirectory must supply rules for building sources it contributes
src/ats/%.o: ../src/ats/%.cpp
	@echo 'Building file: $<'
	@echo 'Invoking: Cygwin C++ Compiler'
	g++ -O0 -g3 -Wall -c -fmessage-length=0 -MMD -MP -MF"$(@:%.o=%.d)" -MT"$(@)" -o "$@" "$<"
	@echo 'Finished building: $<'
	@echo ' '


