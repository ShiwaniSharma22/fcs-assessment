package com.fulfilment.application.monolith.stores;

import jakarta.enterprise.context.ApplicationScoped;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Slf4j
@ApplicationScoped
public class LegacyStoreManagerGateway {

  public void createStoreOnLegacySystem(Store store) {
    writeToFile(store);
  }

  public void updateStoreOnLegacySystem(Store store) {
    writeToFile(store);
  }

  private void writeToFile(Store store) {
    Path tempFile = null;

    try {
      // Step 1: Create a temporary file
      tempFile = Files.createTempFile(store.name, ".txt");
      log.debug("Temporary file created at: {}", tempFile);

      // Step 2: Write data to the temporary file
      String content = "Store created. [ name ="
              + store.name
              + " ] [ items on stock ="
              + store.quantityProductsInStock
              + "]";

      Files.write(tempFile, content.getBytes());
      log.debug("Data written to temporary file.");

      // Step 3: Read data back to verify
      String readContent = Files.readString(tempFile);
      log.debug("Data read from temporary file: {}", readContent);

    } catch (IOException e) {
      throw new IllegalStateException(
              "Failed to synchronise store with legacy system: " + store.name, e);
    } finally {
      // Step 4: Delete the temporary file
      if (tempFile != null) {
        try {
          Files.deleteIfExists(tempFile);
        } catch (IOException e) {
          log.warn("Failed to delete temporary file: {}", tempFile, e);
        }
      }
    }
  }
}