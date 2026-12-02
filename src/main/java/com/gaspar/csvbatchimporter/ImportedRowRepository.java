package com.gaspar.csvbatchimporter;

import com.gaspar.csvbatchimporter.ImportedRow;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ImportedRowRepository extends JpaRepository<ImportedRow, Long> {}
