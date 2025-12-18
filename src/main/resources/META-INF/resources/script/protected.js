function execGET() {
    execSecRestEndPoint(
        REST_SERVER_URL + '/secured',
        null,
        'GET',
        function ( result ) {
            document.querySelector( "#resultView" ).value = JSON.stringify( result );
        },
        function ( err ) {
            console.error( err );
            logout();
        }
    );
}

function execPOST() {
    execSecRestEndPoint(
        REST_SERVER_URL + '/secured',
        {
            data: 'Blah blah POST...'
        },
        'POST',
        function ( result ) {
            document.querySelector( "#resultView" ).value = JSON.stringify( result );
        },
        function ( err ) {
            console.error( err );
            logout();
        }
    );
}

function execPUT() {
    execSecRestEndPoint(
        REST_SERVER_URL + '/secured',
        {
            data: 'Blah blah PUT...'
        },
        'PUT',
        function ( result ) {
            document.querySelector( "#resultView" ).value = JSON.stringify( result );
        },
        function ( err ) {
            console.error( err );
            logout();
        }
    );
}

function execDELETE() {
    execSecRestEndPoint(
        REST_SERVER_URL + '/secured',
        null,
        'DELETE',
        function ( result ) {
            document.querySelector( "#resultView" ).value = JSON.stringify( result );
        },
        function ( err ) {
            console.error( err );
            logout();
        }
    );
}

function logout() {
    const url = new URL( REST_SERVER_URL + '/secured/logout' );
    url.searchParams.append( 'tokensInCookies', 'true' );

    fetch( url, {
        method: 'POST',
        credentials: 'include'
    } ).then( resp => {
        window.location.href = '/index.html';
    } ).catch( err => {
        console.error( err );

        alert( err.message );
    } );
}

document.querySelector( '#execGETBtn' ).addEventListener( 'click', execGET );
document.querySelector( '#execPOSTBtn' ).addEventListener( 'click', execPOST );
document.querySelector( '#execPUTBtn' ).addEventListener( 'click', execPUT );
document.querySelector( '#execDELETEBtn' ).addEventListener( 'click', execDELETE );
document.querySelector( '#logoutBtn' ).addEventListener( 'click', logout );

( function onLoad() {
    isAuthCookiePresent( () => {
    }, () => {
        window.location.href = '/index.html';
    } );
} )();
