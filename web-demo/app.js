/* ------------------------------------------------------------------
   Session viewer for the theme park backbone.

   The page has no backend. The Java program writes data/session.js while
   it runs, and this script turns those snapshots into two things: a
   playback of the recorded day, and a workspace for querying the same
   data the way the console program reports it.
------------------------------------------------------------------- */

(function () {
  "use strict";

  var session = window.PARK_SESSION;
  var timelineBody = document.getElementById("timeline-body");
  var emptyState = document.getElementById("empty-state");

  if (!session || !Array.isArray(session.scenes) || session.scenes.length === 0) {
    emptyState.hidden = false;
    timelineBody.hidden = true;
    return;
  }

  var scenes = session.scenes;

  /* ----------------------------------------------------------------
     People registry: every person who appears anywhere in the run.
  ---------------------------------------------------------------- */

  var people = {};
  scenes.forEach(function (scene) {
    (scene.people || []).forEach(function (person) {
      if (!people[person.id]) {
        people[person.id] = person;
      }
    });
  });

  function personName(id) {
    return people[id] ? people[id].name : id;
  }

  function initials(name) {
    var parts = String(name).trim().split(/\s+/);
    if (parts.length === 1) {
      return parts[0].slice(0, 2).toUpperCase();
    }
    return (parts[0].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase();
  }

  /* ----------------------------------------------------------------
     Small DOM helpers.
  ---------------------------------------------------------------- */

  function el(tag, className, text) {
    var node = document.createElement(tag);
    if (className) {
      node.className = className;
    }
    if (text !== undefined && text !== null) {
      node.textContent = String(text);
    }
    return node;
  }

  function clear(node) {
    while (node.firstChild) {
      node.removeChild(node.firstChild);
    }
  }

  function escapeHtml(value) {
    return String(value)
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");
  }

  function uniqueSorted(list) {
    var seen = {};
    var result = [];
    list.forEach(function (item) {
      if (!seen[item]) {
        seen[item] = true;
        result.push(item);
      }
    });
    return result;
  }

  /* ----------------------------------------------------------------
     Shared state.
  ---------------------------------------------------------------- */

  var state = {
    index: 0,
    playing: false,
    speed: 1,
    timer: null,
    selectedVisitor: null,
    labSort: "age",
    labQuery: "",
    distinct: true,
    selectedAttraction: null
  };

  var scene = function () {
    return scenes[state.index];
  };

  /* ================================================================
     VIEW 1 - the recorded timeline.
  ================================================================ */

  var kpisNode = document.getElementById("kpis");
  var attractionsNode = document.getElementById("attractions");
  var feedNode = document.getElementById("feed");
  var partNode = document.getElementById("scene-part");
  var titleNode = document.getElementById("scene-title");
  var countNode = document.getElementById("scene-count");
  var scrubber = document.getElementById("scrubber");
  var chaptersNode = document.getElementById("chapters");
  var playButton = document.getElementById("btn-play");
  var prevButton = document.getElementById("btn-prev");
  var nextButton = document.getElementById("btn-next");

  scrubber.max = String(scenes.length - 1);

  function sceneTotals(current) {
    var servedIds = [];
    var waiting = 0;
    var cycles = 0;
    current.attractions.forEach(function (attraction) {
      waiting += attraction.queue.length;
      cycles += attraction.cycles;
      attraction.served.forEach(function (id) {
        servedIds.push(id);
      });
    });
    return {
      waiting: waiting,
      cycles: cycles,
      distinctServed: uniqueSorted(servedIds).length,
      seats: current.counter
    };
  }

  function renderKpis() {
    var current = scene();
    var totals = sceneTotals(current);
    var cards = [
      { label: "Seats served", value: totals.seats, tone: "is-amber" },
      { label: "Different visitors served", value: totals.distinctServed, tone: "is-teal" },
      { label: "Waiting right now", value: totals.waiting, tone: "is-blue" },
      { label: "Cycles completed", value: totals.cycles, tone: "is-violet" }
    ];

    clear(kpisNode);
    cards.forEach(function (card) {
      var box = el("div", "kpi " + card.tone);
      box.appendChild(el("div", "label", card.label));
      var value = el("div", "value");
      value.appendChild(el("span", null, card.value));
      box.appendChild(value);
      kpisNode.appendChild(box);
    });
  }

  function chipFor(id) {
    var person = people[id];
    var chip = el("span", "chip");
    chip.title = person ? person.name + " (" + id + ")" : id;
    chip.appendChild(el("span", "avatar", person ? initials(person.name) : "?"));
    chip.appendChild(el("span", null, person ? person.name.split(" ")[0] : id));
    return chip;
  }

  /*
     Part 1 of the run is about people rather than attractions, so a scene with
     no attractions shows the roster that was captured for it.
  */
  function renderRoster(peopleInScene) {
    var wrapper = el("div", "roster");

    if (!peopleInScene || !peopleInScene.length) {
      wrapper.appendChild(el("p", "hint", "This scene has neither attractions nor people recorded."));
      attractionsNode.appendChild(wrapper);
      return;
    }

    var groups = [
      {
        title: "Staff on duty",
        rows: peopleInScene.filter(function (person) { return person.kind === "STAFF"; })
      },
      {
        title: "Visitors in the park",
        rows: peopleInScene.filter(function (person) { return person.kind !== "STAFF"; })
      }
    ];

    groups.forEach(function (group) {
      if (!group.rows.length) {
        return;
      }
      var block = el("div", "roster-group");
      block.appendChild(el("h4", null, group.title + " (" + group.rows.length + ")"));
      var grid = el("div", "people-grid");

      group.rows.forEach(function (person) {
        var card = el("div", "person-card");
        card.appendChild(el("span", "avatar", initials(person.name)));
        var text = el("div");
        text.appendChild(el("div", "person-name", person.name));
        text.appendChild(el("div", "person-meta",
          (person.kind === "STAFF" ? "Staff " : "Visitor ") + person.id +
          " \u00b7 age " + person.age + " \u00b7 " + person.extra));
        card.appendChild(text);
        grid.appendChild(card);
      });

      block.appendChild(grid);
      wrapper.appendChild(block);
    });

    attractionsNode.appendChild(wrapper);
  }

  function renderAttractions() {
    var current = scene();
    var maxServed = 1;
    current.attractions.forEach(function (attraction) {
      maxServed = Math.max(maxServed, attraction.served.length);
    });

    clear(attractionsNode);
    attractionsNode.classList.toggle("is-roster", current.attractions.length === 0);

    if (!current.attractions.length) {
      renderRoster(current.people);
      return;
    }

    current.attractions.forEach(function (attraction, cardIndex) {
      var card = el("article", "attraction");
      card.dataset.kind = attraction.kind;
      card.style.animationDelay = (cardIndex * 45) + "ms";

      var head = el("div", "attraction-head");
      var titleBox = el("div");

      var name = el("div", "attraction-name");
      name.appendChild(document.createTextNode(attraction.name + " "));
      name.appendChild(el("span", "attraction-id", attraction.id));
      titleBox.appendChild(name);

      var badge = el("span", "badge " + (attraction.kind === "Show" ? "show" : "ride"), attraction.kind);
      head.appendChild(titleBox);

      var badges = el("div");
      badges.style.display = "flex";
      badges.style.gap = "6px";
      badges.appendChild(badge);
      if (attraction.inspection && attraction.inspection.indexOf("closed") === 0) {
        badges.appendChild(el("span", "badge closed", "Closed"));
      } else if (attraction.inspection && attraction.inspection.indexOf("last inspection") !== -1) {
        var inspectedBadge = el("span", "badge muted", "Inspected");
        inspectedBadge.title = attraction.inspection;
        badges.appendChild(inspectedBadge);
      }
      head.appendChild(badges);
      card.appendChild(head);

      var meta = el("div", "attraction-meta");
      var operator = el("span");
      operator.appendChild(document.createTextNode("Operator "));
      operator.appendChild(el("strong", null, attraction.operatorName || "none"));
      meta.appendChild(operator);

      var seats = el("span");
      seats.appendChild(document.createTextNode("Seats "));
      seats.appendChild(el("strong", null, attraction.seats));
      meta.appendChild(seats);

      var cycles = el("span");
      cycles.appendChild(document.createTextNode("Cycles "));
      cycles.appendChild(el("strong", null, attraction.cycles));
      meta.appendChild(cycles);

      if (attraction.inspection) {
        card.title = "Inspection: " + attraction.inspection;
      }
      card.appendChild(meta);

      var queueLabel = el("div", "queue-label");
      queueLabel.appendChild(el("span", null, "Waiting line"));
      queueLabel.appendChild(el("span", "count", attraction.queue.length));
      card.appendChild(queueLabel);

      var chips = el("div", "chips");
      if (attraction.queue.length === 0) {
        chips.appendChild(el("span", "chip empty", "Nobody waiting"));
      } else {
        attraction.queue.slice(0, 10).forEach(function (id) {
          chips.appendChild(chipFor(id));
        });
        if (attraction.queue.length > 10) {
          chips.appendChild(el("span", "chip empty", "+" + (attraction.queue.length - 10) + " more"));
        }
      }
      card.appendChild(chips);

      var bar = el("div", "served-bar");
      var track = el("div", "served-track");
      var fill = el("div", "served-fill");
      var ratio = Math.round((attraction.served.length / maxServed) * 100);
      track.appendChild(fill);
      bar.appendChild(track);
      bar.appendChild(el("span", "served-value", attraction.served.length + " served"));
      card.appendChild(bar);
      attractionsNode.appendChild(card);

      // Set the width after the node is in the document so the transition runs.
      window.requestAnimationFrame(function () {
        fill.style.width = Math.max(ratio, attraction.served.length ? 6 : 0) + "%";
      });
    });
  }

  /* Diff two consecutive snapshots into a readable list of changes. */
  function describeChange(index) {
    var current = scenes[index];
    var previous = index > 0 ? scenes[index - 1] : null;
    var items = [];

    if (!previous) {
      if (current.attractions.length) {
        items.push({ type: "quiet", text: "The park opens with " + current.attractions.length + " attractions." });
      } else {
        items.push({ type: "quiet", text: current.people.length + " staff and visitors are on the books." });
      }
      return items;
    }

    var before = {};
    previous.attractions.forEach(function (attraction) {
      before[attraction.id] = attraction;
    });

    current.attractions.forEach(function (attraction) {
      var earlier = before[attraction.id];
      if (!earlier) {
        items.push({
          type: "quiet",
          text: attraction.name + " appears here with " + attraction.queue.length + " waiting."
        });
        return;
      }

      var wasQueued = {};
      earlier.queue.forEach(function (id) {
        wasQueued[id] = true;
      });
      attraction.queue.forEach(function (id) {
        if (!wasQueued[id]) {
          items.push({ type: "join", text: personName(id) + " joined the line at " + attraction.name + "." });
        }
      });

      var newServed = attraction.served.slice(earlier.served.length);
      if (newServed.length) {
        var names = newServed.map(personName).join(", ");
        items.push({
          type: "serve",
          text: attraction.name + " served " + newServed.length +
            (newServed.length === 1 ? " visitor" : " visitors") + ": " + names + "."
        });
      }

      var newCycles = attraction.cycles - earlier.cycles;
      if (newCycles > 0) {
        items.push({
          type: "cycle",
          text: attraction.name + " completed " + (newCycles === 1 ? "a cycle" : newCycles + " cycles") +
            " (" + attraction.cycles + " today)."
        });
      }
    });

    if (!items.length) {
      items.push({ type: "quiet", text: "Nothing changed between these two snapshots." });
    }
    return items;
  }

  function renderFeed() {
    clear(feedNode);
    describeChange(state.index).forEach(function (item, position) {
      var row = el("li");
      row.dataset.type = item.type;
      row.style.animationDelay = (position * 40) + "ms";
      row.appendChild(el("span", "dot"));
      var body = el("span");
      body.innerHTML = item.text;
      row.appendChild(body);
      feedNode.appendChild(row);
    });
  }

  function renderChapters() {
    clear(chaptersNode);
    scenes.forEach(function (current, index) {
      var button = el("button", "chapter" + (index === state.index ? " is-active" : ""));
      button.type = "button";
      button.dataset.index = String(index);
      button.appendChild(el("b", null, "P" + current.part));
      button.appendChild(document.createTextNode(shortTitle(current.title)));
      button.title = current.title;
      button.addEventListener("click", function () {
        stop();
        goTo(index);
      });
      chaptersNode.appendChild(button);
    });
  }

  function shortTitle(title) {
    return title.length > 24 ? title.slice(0, 23) + "\u2026" : title;
  }

  function renderHeader() {
    var current = scene();
    partNode.textContent = "Part " + current.part;
    titleNode.textContent = current.title;
    countNode.textContent = (state.index + 1) + " / " + scenes.length;
    scrubber.value = String(state.index);
    scrubber.style.setProperty("--progress", (scenes.length === 1 ? 0 : (state.index / (scenes.length - 1)) * 100) + "%");

    Array.prototype.forEach.call(chaptersNode.children, function (child, index) {
      child.classList.toggle("is-active", index === state.index);
    });

    // Keep the current chapter visible in the horizontal strip. The rectangles
    // are compared against the strip itself, so the result does not depend on
    // where the strip happens to sit on the page.
    var activeChapter = chaptersNode.children[state.index];
    if (activeChapter) {
      var strip = chaptersNode.getBoundingClientRect();
      var chip = activeChapter.getBoundingClientRect();
      var offset = (chip.left - strip.left) - (strip.width - chip.width) / 2;
      chaptersNode.scrollLeft = Math.max(0, chaptersNode.scrollLeft + offset);
    }
  }

  function renderTimeline() {
    renderHeader();
    renderKpis();
    renderAttractions();
    renderFeed();
  }

  function goTo(index) {
    if (index < 0) {
      stop();
      return;
    }
    if (index >= scenes.length) {
      stop();
      index = scenes.length - 1;
    }
    if (index === state.index) {
      return;
    }
    state.index = index;
    renderTimeline();
  }

  function next() {
    if (state.index >= scenes.length - 1) {
      stop();
      return;
    }
    state.index += 1;
    renderTimeline();
  }

  function previous() {
    if (state.index === 0) {
      return;
    }
    state.index -= 1;
    renderTimeline();
  }

  function setPlayIcon(playing) {
    var play = playButton.querySelector(".ic-play");
    var pause = playButton.querySelector(".ic-pause");
    play.hidden = playing;
    pause.hidden = !playing;
    playButton.setAttribute("aria-label", playing ? "Pause" : "Play");
  }

  function tick() {
    if (!state.playing) {
      return;
    }
    if (state.index >= scenes.length - 1) {
      stop();
      return;
    }
    next();
  }

  function play() {
    if (state.playing) {
      return;
    }
    state.playing = true;
    setPlayIcon(true);
    if (state.index >= scenes.length - 1) {
      state.index = 0;
      renderTimeline();
    }
    state.timer = window.setInterval(tick, Math.round(1500 / state.speed));
  }

  function stop() {
    state.playing = false;
    setPlayIcon(false);
    if (state.timer) {
      window.clearInterval(state.timer);
      state.timer = null;
    }
  }

  playButton.addEventListener("click", function () {
    if (state.playing) {
      stop();
    } else {
      play();
    }
  });
  nextButton.addEventListener("click", function () {
    stop();
    next();
  });
  prevButton.addEventListener("click", function () {
    stop();
    previous();
  });
  scrubber.addEventListener("input", function () {
    stop();
    goTo(parseInt(scrubber.value, 10));
  });

  Array.prototype.forEach.call(document.querySelectorAll(".speed-btn"), function (button) {
    button.addEventListener("click", function () {
      Array.prototype.forEach.call(document.querySelectorAll(".speed-btn"), function (other) {
        other.classList.remove("is-active");
      });
      button.classList.add("is-active");
      state.speed = parseFloat(button.dataset.speed);
      if (state.playing) {
        window.clearInterval(state.timer);
        state.timer = window.setInterval(tick, Math.round(1500 / state.speed));
      }
    });
  });

  document.addEventListener("keydown", function (event) {
    var tag = (event.target.tagName || "").toLowerCase();
    if (tag === "input" || tag === "textarea") {
      return;
    }
    if (event.key === " ") {
      event.preventDefault();
      if (state.playing) {
        stop();
      } else {
        play();
      }
    } else if (event.key === "ArrowRight") {
      stop();
      next();
    } else if (event.key === "ArrowLeft") {
      stop();
      previous();
    }
  });

  /* ================================================================
     VIEW 2 - the data lab.
  ================================================================ */

  var visitorTable = document.getElementById("visitor-table");
  var visitorNote = document.getElementById("visitor-note");
  var searchInput = document.getElementById("visitor-search");
  var distinctToggle = document.getElementById("distinct-toggle");
  var pickerNode = document.getElementById("attraction-picker");
  var detailNode = document.getElementById("attraction-detail");
  var lookupForm = document.getElementById("lookup-form");
  var lookupInput = document.getElementById("lookup-input");
  var lookupResult = document.getElementById("lookup-result");

  /* The last snapshot of each attraction is its finished state. */
  function finalAttractions() {
    var byId = {};
    var order = [];
    scenes.forEach(function (current) {
      current.attractions.forEach(function (attraction) {
        if (!byId[attraction.id]) {
          byId[attraction.id] = attraction;
          order.push(attraction.id);
        } else {
          byId[attraction.id] = attraction;
        }
      });
    });
    return order.map(function (id) {
      return byId[id];
    });
  }

  var finalState = finalAttractions();

  /* One row per visit, straight from the finished visit histories. */
  function allVisits() {
    var visits = [];
    finalState.forEach(function (attraction) {
      attraction.served.forEach(function (id, position) {
        visits.push({ id: id, attraction: attraction.name, attractionId: attraction.id, order: position + 1 });
      });
    });
    return visits;
  }

  function personVisits() {
    var byPerson = {};
    allVisits().forEach(function (visit) {
      var record = byPerson[visit.id];
      if (!record) {
        record = byPerson[visit.id] = {
          id: visit.id,
          visits: 0,
          attractions: []
        };
      }
      record.visits += 1;
      if (record.attractions.indexOf(visit.attraction) === -1) {
        record.attractions.push(visit.attraction);
      }
    });
    return Object.keys(byPerson).map(function (id) {
      return byPerson[id];
    });
  }

  function sortRows(rows) {
    var sorted = rows.slice();
    if (state.labSort === "age") {
      sorted.sort(function (a, b) {
        var ageA = a.person ? a.person.age : 0;
        var ageB = b.person ? b.person.age : 0;
        if (ageA !== ageB) {
          return ageA - ageB;
        }
        return String(a.person ? a.person.name : "").localeCompare(String(b.person ? b.person.name : ""));
      });
    } else if (state.labSort === "name") {
      sorted.sort(function (a, b) {
        var nameA = a.person ? a.person.name : "";
        var nameB = b.person ? b.person.name : "";
        var byName = String(nameA).localeCompare(String(nameB));
        if (byName !== 0) {
          return byName;
        }
        var ticketA = a.person ? a.person.extra : "";
        var ticketB = b.person ? b.person.extra : "";
        var byTicket = String(ticketA).localeCompare(String(ticketB));
        if (byTicket !== 0) {
          return byTicket;
        }
        return String(a.id).localeCompare(String(b.id));
      });
    } else {
      sorted.sort(function (a, b) {
        if (b.visits !== a.visits) {
          return b.visits - a.visits;
        }
        return String(a.person ? a.person.name : "").localeCompare(String(b.person ? b.person.name : ""));
      });
    }
    return sorted;
  }

  function matchesQuery(row) {
    if (!state.labQuery) {
      return true;
    }
    var query = state.labQuery.toLowerCase();
    var name = row.person ? row.person.name.toLowerCase() : "";
    return name.indexOf(query) !== -1 || String(row.id).indexOf(query) !== -1;
  }

  function buildRows() {
    if (state.distinct) {
      return sortRows(personVisits().map(function (record) {
        return {
          kind: "person",
          id: record.id,
          person: people[record.id],
          visits: record.visits,
          attractions: record.attractions
        };
      }).filter(matchesQuery));
    }
    return sortRows(allVisits().map(function (visit) {
      return {
        kind: "visit",
        id: visit.id,
        person: people[visit.id],
        visits: 1,
        attraction: visit.attraction,
        order: visit.order
      };
    }).filter(matchesQuery));
  }

  function renderVisitorTable() {
    var body = visitorTable.querySelector("tbody");
    clear(body);
    var rows = buildRows();

    rows.forEach(function (row) {
      var tr = el("tr");
      tr.dataset.id = row.id;
      if (state.selectedVisitor === row.id) {
        tr.classList.add("is-selected");
      }

      var whoCell = el("td");
      var who = el("div", "who");
      who.appendChild(el("span", "avatar", row.person ? initials(row.person.name) : "?"));
      who.appendChild(el("span", null, row.person ? row.person.name : row.id));
      whoCell.appendChild(who);
      tr.appendChild(whoCell);

      tr.appendChild(el("td", "pid", row.id));
      tr.appendChild(el("td", "num", row.person ? row.person.age : "-"));
      tr.appendChild(el("td", null, "")).appendChild(el("span", "tag", row.person ? row.person.extra : "-"));

      var visitsCell = el("td", "num", String(row.visits));
      tr.appendChild(visitsCell);

      var attractionsCell = el("td");
      attractionsCell.appendChild(el("span", "tag", row.kind === "visit"
        ? row.attraction
        : row.attractions.join(", ")));
      tr.appendChild(attractionsCell);

      tr.addEventListener("click", function () {
        state.selectedVisitor = state.selectedVisitor === row.id ? null : row.id;
        renderVisitorTable();
        renderAttractionDetail();
      });
      body.appendChild(tr);
    });

    if (!rows.length) {
      var emptyRow = el("tr");
      var cell = el("td", null, "No visitor matches that search.");
      cell.colSpan = 6;
      emptyRow.appendChild(cell);
      body.appendChild(emptyRow);
    }

    var peopleCount = personVisits().length;
    var visitCount = allVisits().length;
    visitorNote.textContent = peopleCount + " different visitors took " + visitCount +
      " seats in total" + (state.distinct ? "; each person is listed once." : "; each seat is its own row.");
  }

  function renderPicker() {
    clear(pickerNode);
    finalState.forEach(function (attraction) {
      var button = el("button", "picker-btn" + (state.selectedAttraction === attraction.id ? " is-active" : ""));
      button.type = "button";
      button.textContent = attraction.name + " (" + attraction.id + ")";
      button.addEventListener("click", function () {
        state.selectedAttraction = attraction.id;
        renderPicker();
        renderAttractionDetail();
        setLookupMessage("", "");
      });
      pickerNode.appendChild(button);
    });

    // Open on the busiest attraction so the panel has something to show.
    if (!state.selectedAttraction && finalState.length) {
      var busiest = finalState[0];
      finalState.forEach(function (candidate) {
        if (candidate.served.length > busiest.served.length) {
          busiest = candidate;
        }
      });
      state.selectedAttraction = busiest.id;
    }
  }

  function findAttraction(id) {
    for (var i = 0; i < finalState.length; i++) {
      if (finalState[i].id === id) {
        return finalState[i];
      }
    }
    return null;
  }

  function renderAttractionDetail() {
    var attraction = findAttraction(state.selectedAttraction);
    clear(detailNode);
    if (!attraction) {
      detailNode.appendChild(el("p", "hint", "Pick an attraction to see what it served."));
      return;
    }

    var peopleServed = uniqueSorted(attraction.served).length;

    var head = el("div", "detail-head");
    var titleBox = el("div");
    titleBox.appendChild(el("h3", null, attraction.name));
    var badge = el("span", "badge " + (attraction.kind === "Show" ? "show" : "ride"), attraction.kind);
    head.appendChild(titleBox);
    head.appendChild(badge);
    detailNode.appendChild(head);

    var stats = el("div", "detail-stats");
    [
      { k: "Seats served", v: attraction.served.length },
      { k: "Different visitors", v: peopleServed },
      { k: "Cycles", v: attraction.cycles }
    ].forEach(function (stat) {
      var box = el("div", "detail-stat");
      box.appendChild(el("div", "k", stat.k));
      box.appendChild(el("div", "v", String(stat.v)));
      stats.appendChild(box);
    });
    detailNode.appendChild(stats);

    var meta = el("p", "hint");
    meta.textContent = "Operator: " + (attraction.operatorName || "none") +
      " | Seats per cycle: " + attraction.seats +
      (attraction.inspection ? " | Inspection: " + attraction.inspection : "");
    detailNode.appendChild(meta);

    detailNode.appendChild(el("h4", null, "Visit history, in the order served"));
    var list = el("ul", "history-list");
    if (!attraction.served.length) {
      list.appendChild(el("li", null, "This attraction served nobody in the recording."));
    }
    attraction.served.forEach(function (id, position) {
      var row = el("li");
      if (state.selectedVisitor === id) {
        row.classList.add("is-hit");
      }
      var left = el("span");
      left.appendChild(el("span", "order", String(position + 1).padStart(2, "0") + " "));
      left.appendChild(document.createTextNode(personName(id)));
      row.appendChild(left);
      row.appendChild(el("span", "order", id));
      list.appendChild(row);
    });
    detailNode.appendChild(list);

    var queue = el("p", "hint");
    queue.style.marginTop = "14px";
    queue.textContent = "Still waiting at the end: " + attraction.queue.length + " visitors.";
    detailNode.appendChild(queue);
  }

  function setLookupMessage(text, tone) {
    lookupResult.textContent = text;
    lookupResult.className = "lookup-result" + (tone ? " " + tone : "");
  }

  lookupForm.addEventListener("submit", function (event) {
    event.preventDefault();
    var query = lookupInput.value.trim();
    if (!query) {
      setLookupMessage("Type an attraction identifier such as 701.", "is-bad");
      return;
    }
    var attraction = findAttraction(query);
    if (!attraction) {
      setLookupMessage("No attraction with identifier " + query + ".", "is-bad");
      return;
    }
    state.selectedAttraction = attraction.id;
    renderPicker();
    renderAttractionDetail();
    setLookupMessage("Found " + attraction.kind.toLowerCase() + " " + attraction.name +
      " with " + attraction.served.length + " seats served.", "is-good");
  });

  searchInput.addEventListener("input", function () {
    state.labQuery = searchInput.value.trim();
    renderVisitorTable();
  });

  distinctToggle.addEventListener("change", function () {
    state.distinct = distinctToggle.checked;
    renderVisitorTable();
  });

  Array.prototype.forEach.call(document.querySelectorAll(".seg-btn"), function (button) {
    button.addEventListener("click", function () {
      Array.prototype.forEach.call(document.querySelectorAll(".seg-btn"), function (other) {
        other.classList.remove("is-active");
      });
      button.classList.add("is-active");
      state.labSort = button.dataset.sort;
      renderVisitorTable();
    });
  });

  /* ----------------------------------------------------------------
     Tabs.
  ---------------------------------------------------------------- */

  var tabs = document.querySelectorAll(".tab");
  var timelineView = document.getElementById("view-timeline");
  var labView = document.getElementById("view-lab");

  /* Switching views also updates the address, so index.html#lab can be linked. */
  function selectView(target) {
    Array.prototype.forEach.call(tabs, function (other) {
      var active = other.dataset.view === target;
      other.classList.toggle("is-active", active);
      other.setAttribute("aria-selected", active ? "true" : "false");
    });
    timelineView.classList.toggle("is-active", target === "timeline");
    labView.classList.toggle("is-active", target === "lab");
    timelineView.hidden = target !== "timeline";
    labView.hidden = target !== "lab";

    if (target === "lab") {
      renderPicker();
      renderAttractionDetail();
      renderVisitorTable();
      stop();
    }
  }

  Array.prototype.forEach.call(tabs, function (tab) {
    tab.addEventListener("click", function () {
      selectView(tab.dataset.view);
      if (window.history && window.history.replaceState) {
        window.history.replaceState(null, "", tab.dataset.view === "lab" ? "#lab" : "#timeline");
      }
    });
  });

  /* ----------------------------------------------------------------
     Start.
  ---------------------------------------------------------------- */

  renderChapters();
  renderTimeline();
  renderPicker();
  renderAttractionDetail();
  renderVisitorTable();

  if (window.location.hash === "#lab") {
    selectView("lab");
  }

  // A scene can be linked directly, for example index.html#s6.
  var deepLink = /^#s(\d+)$/.exec(window.location.hash);
  if (deepLink) {
    var wanted = parseInt(deepLink[1], 10) - 1;
    state.index = Math.max(0, Math.min(scenes.length - 1, wanted));
    renderTimeline();
  } else if (window.location.hash !== "#lab") {
    // Play automatically once the page is ready, so the replay greets the reader.
    window.setTimeout(play, 700);
  }

  document.getElementById("footer-meta").textContent =
    scenes.length + " recorded scenes | " + Object.keys(people).length + " people | " +
    finalState.length + " attractions";

})();
