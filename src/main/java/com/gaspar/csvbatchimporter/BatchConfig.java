package com.gaspar.csvbatchimporter;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class BatchConfig {

  @Bean
  public FlatFileItemReader<ImportedRow> csvReader() {
    return new FlatFileItemReaderBuilder<ImportedRow>()
            .name("importedRowItemReader")
            .resource(new ClassPathResource("input.csv"))
            .linesToSkip(1)
            .delimited()
            .delimiter(",")
            .names("externalId", "type", "payload")
            .fieldSetMapper(fieldSet -> new ImportedRow
                (
                 fieldSet.readString("externalId"), fieldSet.readString("type"), fieldSet.readString("payload"))
                )
            .build();
  }

  @Bean
  public ItemWriter<ImportedRow> csvWriter(ImportedRowRepository repository) {
    return chunk -> repository.saveAll(chunk.getItems());
  }

  @Bean
  public Step importCsvStep(JobRepository jobRepository, PlatformTransactionManager transactionManager,
      FlatFileItemReader<ImportedRow> reader,
      CsvItemProcessor processor,
      ItemWriter<ImportedRow> writer) {

	  return new StepBuilder("importCsvStep", jobRepository) 
				  .<ImportedRow, ImportedRow>chunk(100).transactionManager(transactionManager) 
				  .reader(reader)
          .processor(processor)
				  .writer(writer)
				  .build();
  }

  @Bean
  public Job importCsvJob(JobRepository jobRepository, Step importCsvStep) {
    return new JobBuilder("importCsvJob", jobRepository)
              .start(importCsvStep)
              .build();
  }
}
