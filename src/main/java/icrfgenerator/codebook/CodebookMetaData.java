package icrfgenerator.codebook;

import java.util.List;

public interface CodebookMetaData {

    /**
     * returns the list of simple languages (e.g. en, nl) for a dataset identifier
     * @param datasetIdentifier dataset identifier
     * @return list of simple languages
     */
    List<String> getDatasetSimpleLanguages(String datasetIdentifier);

    /**
     * returns the list of extended languages (e.g. en-UK, en-US) for a dataset identifier and simpleLanguage (en)
     * @param datasetIdentifier dataset identifier
     * @param simpleLanguage    simple language
     * @return list of extended languages
     */
    List<String> getDatasetExtendedLanguagesForSimpleLanguage(String datasetIdentifier, String simpleLanguage);

    /**
     * returns the effective date
     * @param datasetIdentifier dataset identifier
     * @return effective date string
     */
    String getDatasetEffectiveDateFormattedString(String datasetIdentifier);

    /**
     * ART-DECOR can have an effectiveDate which looks like "2021-07-20T24:00:00"
     * turning that into a proper date using a dateFormatter changes it to "2021-07-21T00:00:00"
     * Unfortunately that breaks the codebook retrieval process, which nowadays needs this effectiveDate.
     * @param datasetIdentifier dataset identifier
     * @return original string representation of the effective date
     */
    String getDatasetEffectiveDateOriginalString(String datasetIdentifier);

    /**
     * returns the dataset's name
     * @param datasetIdentifier dataset identifier
     * @return the dataset's name
     */
    String getDatasetName(String datasetIdentifier);

    /**
     * returns the dataset's version
     * @param datasetIdentifier dataset identifier
     * @return the dataset's version
     */
    String getDatasetVersion(String datasetIdentifier);

    /**
     * returns a list with all the dataset identifiers
     * @return a list with all the dataset identifiers
     */
    List<String> getCodebookDatasetIdentifiers();

    /**
     * returns the date of the latest published release of the codebook's project, if any
     * (currently only relevant for ART-DECOR)
     * @return the release date (e.g. 2026-04-22T14:12:30) or null if there is none
     */
    default String getLatestReleaseDate(){
        return null;
    }
}
