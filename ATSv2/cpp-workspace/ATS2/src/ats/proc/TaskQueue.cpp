/*
 * TaskQueue.cpp
 *
 *  Created on: Apr 18, 2020
 *      Author: JX
 */

#include "TaskQueue.h"
#include <mutex>
#include <condition_variable>

namespace ATS {

TaskQueue::TaskQueue() :
		cmd_queue{},
		_lock{},
		_null{}
{

}

TaskQueue::~TaskQueue() {
}


void
TaskQueue::pushTask(Cmd * task)
{
    {
    	std::unique_lock<std::mutex> lck(_lock);

    	cmd_queue.push(task);
    }
}
Cmd *
TaskQueue::popTask()			// non-blocking pop
{
	Cmd * ret = &_null;
    {
		std::unique_lock<std::mutex> lck(_lock);

		if (!cmd_queue.empty()) {
			ret = (Cmd *)cmd_queue.front();
			cmd_queue.pop();
		}
    }
    return ret;
}

} /* namespace ATS */
