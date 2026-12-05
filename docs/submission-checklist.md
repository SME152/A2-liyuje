# Submission checklist

What the brief asks for, where it is, and what still has to be done by hand.

## 1. The Java project (zip)

The brief wants the project zipped as `A2-username.zip`. Build it with:

```powershell
tools\package.bat
```

(on macOS or Linux, `javac -d bin src/*.java` then zip the folder by hand)

which compiles first (so a broken build cannot be zipped) and writes
`A2-liyuje.zip` next to the project folder containing `src/`, `docs/`, `tools/`,
`README.md` and the finished dashboard. Compiled output and the `.git` folder are
left out.

- [ ] Confirm the user name in `A2-liyuje` matches your MySCU user name. If it does
      not, rename the folder and the zip, and update the title in `README.md`.
- [ ] Upload the zip to the MySCU submission link.

## 2. GitHub repository

- [ ] Create an empty repository on GitHub (private is allowed).
- [ ] Push this folder:

```bash
git remote add origin https://github.com/<your-account>/<repo>.git
git push -u origin main
```

- [ ] If the repository is private, invite the tutor and the unit assessor as
      collaborators, as the brief requires.
- [ ] Add the repository link in the submission comments.

The history is the evidence of work progress: `git log --oneline` shows each step of
the build with a message describing it.

## 3. WakaTime

The brief asks for time tracking on the project.

- [ ] Install the WakaTime plugin in your IDE and log in.
- [ ] Open this project in the IDE for the remaining work (the plugin records per
      project, so make sure the displayed project name is the one you report).
- [ ] Export the report and attach it as `A2-liyuje-WakaTime.png` (or `.pdf`).

## 4. Video (maximum 5 minutes)

- [ ] Cover the four pillars and the collection choices, pointing at the code; the
      per-part notes in `docs/design-notes.md` are the material to talk from.
- [ ] Upload to your SCU OneDrive and create a shareable link.
- [ ] Put the link in the submission comments.

## 5. GenAI declaration

The brief requires exactly one of the two statements, in the submission comments.
Choose the one that is true for your submission and paste it verbatim from the
brief:

- If AI tools were used: the "I acknowledge that I have used Generative AI tools..."
  statement, naming the tools and what they were used for.
- If not: "I acknowledge that I have not knowingly used GenAI to complete this
  assessment."

- [ ] Statement chosen and pasted into the comments.

## 6. Final check before you submit

- [ ] `javac -d bin src/*.java` is clean and `java -cp bin AssignmentTwo` runs to the
      end with no exception.
- [ ] The console shows all eight parts (search for `PART 1` through `PART 8`).
- [ ] `web-demo/index.html` opens and both views work after a fresh run.
- [ ] No `bin/`, `*.class`, `.idea/` or `data/*.txt` leftovers are committed
      (`.gitignore` covers them).
- [ ] The zip opens and the sources inside are the ones you pushed.
