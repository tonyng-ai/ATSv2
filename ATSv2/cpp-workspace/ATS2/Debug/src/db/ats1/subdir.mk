################################################################################
# Automatically-generated file. Do not edit!
################################################################################

# Add inputs and outputs from these tool invocations to the build variables 
CPP_SRCS += \
../src/db/ats1/ATSTOMapping.cpp 

OBJS += \
./src/db/ats1/ATSTOMapping.o 

CPP_DEPS += \
./src/db/ats1/ATSTOMapping.d 


# Each subdirectory must supply rules for building sources it contributes
src/db/ats1/%.o: ../src/db/ats1/%.cpp
	@echo 'Building file: $<'
	@echo 'Invoking: Cygwin C++ Compiler'
	g++ -O0 -g3 -Wall -c -fmessage-length=0 -MMD -MP -MF"$(@:%.o=%.d)" -MT"$(@)" -o "$@" "$<"
	@echo 'Finished building: $<'
	@echo ' '


