const loginForm = document.querySelector( '#loginForm' );

loginForm.addEventListener( 'submit', ( e ) => {
    e.preventDefault();
    login();
} );

function login() {
    const username = document.querySelector( '#username' ).value.trim();
    const password = document.querySelector( '#password' ).value.trim();
    const usernameError = document.querySelector( '#usernameError' );
    const passwordError = document.querySelector( '#passwordError' );

    let isValid = true;

    if ( !username ) {
        usernameError.style.display = 'block';
        isValid = false;
    } else {
        usernameError.style.display = 'none';
    }

    if ( !password ) {
        passwordError.style.display = 'block';
        isValid = false;
    } else {
        passwordError.style.display = 'none';
    }

    if ( isValid ) {
        const url = new URL( REST_SERVER_URL + '/auth/login' );

        fetch( url, {
            method: 'POST',
            credentials: 'include',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify( {
                username: username,
                password: password,
            } ),
        } ).then( resp => {
            if ( !resp.ok ) {
                var msg = `Authentication failed with status: ${ resp.status }`;

                throw new Error( msg );
            }

            // Authentication OK.
            window.location.href = '/protected.html';
        } ).catch( err => {
            console.error( err );

            alert( err.message );
        } );

    }
}

( function onLoad() {
    isAuthCookiePresent( () => {
        window.location.href = '/protected.html';
    }, () => {
    } );
} )();
