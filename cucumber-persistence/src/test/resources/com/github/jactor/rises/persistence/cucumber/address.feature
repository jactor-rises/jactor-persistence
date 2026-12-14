# language: no
Egenskap: Admin av adresser på jactor-persistence

    Bakgrunn: Logg inn til jactor-persistence
        Gitt base url 'http://localhost:1099/jactor-persistence'
        Og at et autentiseringstoken blir generert

    Scenario: Opprett en adresse
        Gitt endpoint '/address'
        Når en post gjøres for body:
        """
          {
            "addressLine1":"Somewhere",
            "addressLine2":"out",
            "addressLine3":"there",
            "zipCode":"1001",
            "city":"below",
            "country":"no"
          }
        """
        Så skal statuskode være 201
        Og gitt at man legger til id på endepunkt fra respons
        Når man utfører en http get
        Så kan responsen mappes til AddressDto
        Og responsen skal inneholde '"createdBy":"jactor"'
        Og responsen skal inneholde '"modifiedBy":"jactor"'

    Scenario: Endre en adresse
        Gitt endpoint '/address'
        Når en post gjøres for body:
        """
          {
            "addressLine1":"Far far",
            "addressLine2":"away",
            "zipCode":"1001",
            "city":"cloud",
            "country":"cl"
          }
        """
        Så skal statuskode være 201
        Når man utfører en http put for adressen fra respons med body:
        """
          {
            "addressLine1":"Outer rim territories",
            "addressLine2":"Sector 7-G, Dune Sea District",
            "addressLine3":"Dwelling 42, Anchorhead Road",
            "zipCode":"1001",
            "city":"Mos Eisley",
            "country":"Tatooine"
          }
        """
        Så skal statuskode være 202
        Og gitt at man legger til id på endepunkt fra respons
        Når man utfører en http get
        Så kan responsen mappes til AddressDto
        Og responsen skal inneholde '"addressLine1":"Outer rim territories"'
        Og responsen skal inneholde '"addressLine2":"Sector 7-G, Dune Sea District"'
        Og responsen skal inneholde '"addressLine3":"Dwelling 42, Anchorhead Road"'
        Og responsen skal inneholde '"zipCode":"1001"'
        Og responsen skal inneholde '"city":"Mos Eisley"'
        Og responsen skal inneholde '"country":"Tatooine"'

    Scenario: Get addresses by zip code
        Gitt endpoint '/address/zipCode/1001'
        Når man utfører en http get
        Så skal statuskode være 200
        Og respnsen skal være en liste av minst 2 adresser

    Scenario: Slett ubrukte adresser
        Gitt endpoint '/admin/address/clean'
        Når man utfører en http delete
        Så skal statuskode være 200
        Og så skal minst 2 adresser være slettet
