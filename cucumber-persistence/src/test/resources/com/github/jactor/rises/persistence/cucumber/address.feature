# language: no
Egenskap: Addresses on jactor-persistence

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
            "zipCode":"666",
            "city":"below",
            "country":"no"
          }
        """
        Så skal statuskode være 201
