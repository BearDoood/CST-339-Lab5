# Start here

1. Put the files in your repo on one branch
   - Unzip this folder.
   - In PowerShell go to your repo and run: git checkout master, git pull, git checkout -b feature/spring-security
   - Delete your old src folder and pom.xml, then copy everything from this folder into the repo (include the hidden .gitignore).

2. Run it
   - In the repo folder run: powershell -ExecutionPolicy Bypass -File .\run.ps1
   - Enter your database password and the instructor hash when asked.
   - Wait for the tests to pass and for "Started AlbumApplication".

3. Check it by hand (about 10 minutes)
   - http://localhost:8080 loads without login.
   - http://localhost:8080/swagger-ui.html: GET /api/albums returns 401.
   - Register testuser. Log in as testuser and Authorize in Swagger: GET returns 200, POST returns 403, /admin/users returns 403.
   - Log out. Log in as admin with password, change the password, open User Administration, then run POST, PUT, and DELETE in Swagger as admin (201, 200, 204).
   - Disable testuser and confirm the login fails.

4. Publish
   - Run: powershell -ExecutionPolicy Bypass -File .\publish.ps1
   - On GitHub open a pull request from feature/spring-security into master and merge it.

5. Deploy
   - On your host set DB_URL, DB_USERNAME, DB_PASSWORD, and BOOTSTRAP_ADMIN_HASH, then deploy from master.
   - Repeat the checks from step 3 on the live URL.

Then record the video and write the AI references. The checklist is in the lab's Deliverables section.
