package com.sdetlab.core;

// Sealed interface pozwala nam kontrolować, które klasy mogą ją implementować
public sealed interface OperationResult permits Calculator.Success, Calculator.Error {
    String message();
}