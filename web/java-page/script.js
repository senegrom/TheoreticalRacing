// In the place of each script of the page with the Java engine (publish.sh).
export let Engine, Activity, Board, setText; // Its scripts ask each other for these.
document.getElementById('notice-text').textContent = 'This page has a new version. Reload it. If that does not help, try again in ten minutes.';
document.getElementById('notice').hidden = false;
throw new Error('This page has a new version'); // Nothing of the old one runs.
