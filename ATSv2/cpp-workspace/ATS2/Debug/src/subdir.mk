################################################################################
# Automatically-generated file. Do not edit!
################################################################################

# Add inputs and outputs from these tool invocations to the build variables 
CPP_SRCS += \
../src/ATSL2.cpp \
../src/Globle.cpp \
../src/Logger.cpp \
../src/ats2.cpp 

OBJS += \
./src/ATSL2.o \
./src/Globle.o \
./src/Logger.o \
./src/ats2.o 

CPP_DEPS += \
./src/ATSL2.d \
./src/Globle.d \
./src/Logger.d \
./src/ats2.d 


# Each subdirectory must supply rules for building sources it contributes
src/%.o: ../src/%.cpp
	@echo 'Building file: $<'
	@echo 'Invoking: Cygwin C++ Compiler'
	g++ -O0 -g3 -Wall -c -fmessage-length=0 -MMD -MP -MF"$(@:%.o=%.d)" -MT"$(@)" -o "$@" "$<"
	@echo 'Finished building: $<'
	@echo ' '


