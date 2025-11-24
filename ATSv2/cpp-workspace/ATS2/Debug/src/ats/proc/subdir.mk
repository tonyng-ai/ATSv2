################################################################################
# Automatically-generated file. Do not edit!
################################################################################

# Add inputs and outputs from these tool invocations to the build variables 
CPP_SRCS += \
../src/ats/proc/ATSV1Trigger.cpp \
../src/ats/proc/CancelOrder.cpp \
../src/ats/proc/ChangeOrder.cpp \
../src/ats/proc/CheckNewOrder.cpp \
../src/ats/proc/Cmd.cpp \
../src/ats/proc/NewOrder.cpp \
../src/ats/proc/NullCmd.cpp \
../src/ats/proc/TaskQueue.cpp 

OBJS += \
./src/ats/proc/ATSV1Trigger.o \
./src/ats/proc/CancelOrder.o \
./src/ats/proc/ChangeOrder.o \
./src/ats/proc/CheckNewOrder.o \
./src/ats/proc/Cmd.o \
./src/ats/proc/NewOrder.o \
./src/ats/proc/NullCmd.o \
./src/ats/proc/TaskQueue.o 

CPP_DEPS += \
./src/ats/proc/ATSV1Trigger.d \
./src/ats/proc/CancelOrder.d \
./src/ats/proc/ChangeOrder.d \
./src/ats/proc/CheckNewOrder.d \
./src/ats/proc/Cmd.d \
./src/ats/proc/NewOrder.d \
./src/ats/proc/NullCmd.d \
./src/ats/proc/TaskQueue.d 


# Each subdirectory must supply rules for building sources it contributes
src/ats/proc/%.o: ../src/ats/proc/%.cpp
	@echo 'Building file: $<'
	@echo 'Invoking: Cygwin C++ Compiler'
	g++ -O0 -g3 -Wall -c -fmessage-length=0 -MMD -MP -MF"$(@:%.o=%.d)" -MT"$(@)" -o "$@" "$<"
	@echo 'Finished building: $<'
	@echo ' '


