# iCRF Generator Roadmap
While we aim to improve the tool, please note that implementation of new features may depend on available funding.

## To be investigated further - Requested by Users
- Look into CDISC eCRF Portal as source (perhaps https://www.cdisc.org/cdisc-library/api-documentation#/)
- Add support for linkml

## To be investigated further
- Code signing to, hopefully, alleviate some of the security issues
- Add support for Repeating Groups for some of the EDCs
- Scores of openEHR ordinals (e.g. Glasgow Coma Scale: None = 1 ... Spontaneous = 4). Currently only the answer's code 
  (e.g. at13) and label are exported, not its score. Using the score as the stored value would allow calculations 
  (e.g. a total score in REDCap/Castor), but then the interoperable code is no longer what is stored in the data. 
  Idea: a per-item choice "use the score as the stored value" for ordinals, keeping the code where the format allows 
  (REDCap field annotation, ODM Alias, an extra column in Molgenis EMX). Null flavours (e.g. "not applicable") have no score.
- Check whether it makes sense to remove the default defaultiCRFSettings from the resources to allow it to be updated more easily
- Add option to make a ZIP file of the cached codebooks available for download
- Add a new page which allows the user to give the CRF a name, etc.
- Add support for Research Manager EDC

## Finished!
- Add support for CDISC ODM (NWO-funded)
- Make it possible to more easily add new codebook sources (NWO-funded)
- Add support for OpenEHR as a codebook source (NWO-funded)
- Improve UI for codebooks selection and codebook usage (NWO-funded)
- Support for ART-DECOR 3 (datasets are retrieved via its API, from the project's latest release)
- New user interface that scales to laptop and desktop screens (light/dark theme, Health-RI colours)

## Contact us!
Ideas for improvements? Collaborations? Contact us!
- Sander de Ridder (a.deridder1@amsterdamumc.nl)
- Jeroen Beliën (jam.belien@amsterdamumc.nl)
