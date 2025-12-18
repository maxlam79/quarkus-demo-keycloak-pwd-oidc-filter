function execSecRestEndPoint( restEndPointUrl, data, methodType, successCallback, errorCallback ) {
    // Validate methodType
    const validMethods = [ 'GET', 'POST', 'PUT', 'DELETE' ];

    if ( !validMethods.includes( methodType.toUpperCase() ) ) {
        if ( typeof errorCallback === 'function' ) {
            errorCallback( new Error( 'Invalid method type. Must be GET, POST, PUT, or DELETE.' ) );
        }

        return;
    }

    const config = {
        method: methodType.toUpperCase(),
        credentials: 'include'
    };

    // Only include body for POST and PUT requests
    if ( [ 'POST', 'PUT' ].includes( methodType.toUpperCase() ) && data ) {
        config.body = JSON.stringify( data );
        config.headers = {
            'Content-Type': 'application/json'
        };
    }

    const url = new URL( restEndPointUrl );
    url.searchParams.append( 'tokensInCookies', 'true' );

    return fetch( url, config )
        .then( resp => {
            if ( !resp.ok ) {
                throw new Error( `HTTP error! Status: ${ resp.status }` );
            }

            // Parse JSON only if the response has a body (not for DELETE)
            return resp.text().then( text => text ? JSON.parse( text ) : {} );
        } )
        .then( result => {
            if ( typeof successCallback === 'function' ) {
                successCallback( result );
            }
        } )
        .catch( error => {
            if ( error.message.includes( '401' ) ) {
                alert( 'Security concerns. Routing to login page.' );
                window.location.href = `${ REST_SERVER_URL }/index.html`;
            } else {
                console.error( error );
                if ( typeof errorCallback === 'function' ) {
                    errorCallback( error );
                }
            }
        } );
}

function isAuthCookiePresent( presentCallback, notPresentCallBack ) {
    console.log( "isAuthCookiePresent..." );

    const url = new URL( REST_SERVER_URL + '/auth/cookies' );

    fetch( url, {
        method: 'GET',
        credentials: 'include',
        headers: {
            'Content-Type': 'application/json'
        }
    } ).then( resp => {
        if ( !resp.ok ) {
            throw new Error( msg );
        } else {
            resp.text().then( text => {
                let v = text ? JSON.parse( text ) : {};

                if ( v.present ) {
                    if ( presentCallback ) {
                        presentCallback();
                    }
                } else {
                    if ( notPresentCallBack ) {
                        notPresentCallBack();
                    }
                }
            } );
        }
    } ).catch( err => {
        console.error( err );

        alert( err.message );
    } );
}
