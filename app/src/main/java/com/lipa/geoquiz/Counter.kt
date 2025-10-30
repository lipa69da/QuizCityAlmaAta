package com.lipa.geoquiz

class Counter {
    private var count: Int = 0

    fun increment() {
        count++
    }

    fun decrement() {
        count--
    }

    fun getCount(): Int {
        return count
    }

    fun reset(): Int {
        return 0
    }
}