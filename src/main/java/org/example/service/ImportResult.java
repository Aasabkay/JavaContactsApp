package org.example.service;

/**
 * @param loaded      сколько записей было в файле
 * @param fileVersion версия формата, в которой был записан файл
 */
public record ImportResult(int loaded, int fileVersion) {
}