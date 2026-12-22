package org.jlab.clas.timeline.analysis

import groovy.json.JsonSlurper
import java.security.Security

class REST {

  // ----------------------------------------------------------------------------------
  // workaround INC0575074 and https://github.com/JeffersonLab/clas12-timeline/issues/538
  // - Java 21.0.10+ disables `TLS_RSA_*` suites by default, but `clas12mon.jlab.org` still negotiates one
  // - FIXME: remove this workaround and the `import java.security.Security` if the server is updated
  static {
    Security.setProperty(
      'jdk.tls.disabledAlgorithms',
      Security.getProperty('jdk.tls.disabledAlgorithms')
        .split(/\s*,\s*/)
        .findAll{ it != 'TLS_RSA_*' }
        .join(', '))
  }
  // ----------------------------------------------------------------------------------

  static def get(String urlname) {
    def connection = new URL(urlname).openConnection() as HttpURLConnection
    connection.setRequestProperty( 'User-Agent', 'groovy-2' )
    connection.setRequestProperty( 'Accept', 'application/json' )

    if ( connection.responseCode == 200 ) {
      // get the JSON response
      def json = connection.inputStream.withCloseable { inStream ->
          new JsonSlurper().parse( inStream as InputStream )
      }
      return json
    }

    return null
  }
}
