package com.gaspar.csvbatchimporter;

import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.stereotype.Component;

@Component
public class CsvItemProcessor implements  ItemProcessor<ImportedRow, ImportedRow> {

  @Override
  public ImportedRow process(ImportedRow item) {

    if (item.getExternalId() == null || item.getExternalId().isBlank()) {
      return null;
    }

    return item;
  }
}


