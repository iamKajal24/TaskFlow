
package in.kajalCoder.taskflow.enums;

// BACKEND: Task ke allowed statuses define karta hai.
// Enum use karne se arbitrary/invalid status values se bach sakte hain.
public enum TaskStatus {

    // BACKEND: Task abhi pending hai.
    TODO,

    // BACKEND: Task par kaam chal raha hai.
    IN_PROGRESS,

    // BACKEND: Task complete ho gaya hai.
    COMPLETED
}
