package com.gaspar.csvbatchimporter;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class ImportedRow {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true)
  private String externalId;
  private String payload;
  private String type;

  public ImportedRow(){}

  public ImportedRow(String externalId, String type, String payload) {
    this.externalId = externalId;
    this.payload = payload;
    this.type = type;
  }

  public String getExternalId() { return this.externalId; }
  public String getPayload() { return this.payload; }
  public String getType() { return this.type; }
}
