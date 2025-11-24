/*
 * TaskQueue.h
 *
 *  Created on: Apr 18, 2020
 *      Author: JX
 */

#ifndef SRC_ATS_PROC_TASKQUEUE_H_
#define SRC_ATS_PROC_TASKQUEUE_H_

#include <mutex>
#include <queue>
#include "Cmd.h"
#include "NullCmd.h"

namespace ATS {

class TaskQueue {
public:
	TaskQueue();
	virtual ~TaskQueue();

	void pushTask(Cmd * task);
	Cmd * popTask();			// non-blocking pop

private:
    std::queue<void *> cmd_queue;

    std::mutex 		_lock;

    NullCmd			_null;
};

} /* namespace ATS */

#endif /* SRC_ATS_PROC_TASKQUEUE_H_ */
