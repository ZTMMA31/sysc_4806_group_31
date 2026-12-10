const protocol = window.location.protocol === "https:"
    ? "wss:"
    : "ws:";

const stompClient = new StompJs.Client({
    brokerURL: `${protocol}//${window.location.host}/ws`,

    reconnectDelay: 5000,

    onConnect: function () {
        console.log("WebSocket connected");

        stompClient.subscribe("/topic/projects", function (message) {
            const event = JSON.parse(message.body);

            console.log("Project event received:", event);

            switch (event.action) {
                case "CREATED":
                    addProject(event);
                    break;
                case "UPDATED":
                    updateProject(event);
                    break;

                case "DELETED":
                    removeProject(event);
                    break;

                case "ARCHIVED":
                    archiveProject(event);
                    break;

                case "UNARCHIVED":
                    addProject(event);
                    break;
                    
            }
        });
    }
});

function removeProject(event) {
    const project = document.getElementById(
    `project-${event.projectId}`
    );

    if (project) {
        project.remove();
    }

    //project.html: Display the unregistered message if students registered project gets deleted
    const noRegisteredProject =
        document.getElementById("no-registered-project-msg");

    if (noRegisteredProject) {
        noRegisteredProject.hidden = false;
    }

    // search.html: Update the empty project list message.
    updateEmptyProjectStatus();
}

function archiveProject(event){
    const project = document.getElementById(
    `project-${event.projectId}`
    );
    if (project){
        project.remove();

        // inside this block only targets the project that was archived, no visual errors.
        const noRegisteredProject =
            document.getElementById("no-registered-project-msg");

        if (noRegisteredProject) {
            noRegisteredProject.hidden = false;
        }
    }

    // search.html: Update the empty project list message.
    updateEmptyProjectStatus();
}

// Shared: Update the displayed project information on either page.
function updateProject(event) {
    const project = document.getElementById(
        `project-${event.projectId}`
    );

    if (project) {
        project.querySelector(".project-title").textContent = event.title;
        project.querySelector(".project-description").textContent = event.description;
        project.querySelector(".project-professor").textContent = event.professorUsername;
    }
}

// search.html: Display the empty project list message when no projects remain.
function updateEmptyProjectStatus() {
    const projectList = document.getElementById("project-list");
    const emptyMessage = document.getElementById("empty-project-list");

    if (projectList && emptyMessage) {
        emptyMessage.hidden = projectList.children.length > 0;
    }
}

// search.html: Dynamically add a newly created project to the available projects list.
function addProject(event) {
    const projectList = document.getElementById("project-list");
    const template = document.getElementById("project-template");

    if (!projectList || !template) {
        return;
    }

    // Prevent duplicate projects
    if (document.getElementById(`project-${event.projectId}`)) {
        return;
    }

    // Clone the project template
    const project = template.content
        .querySelector("section").cloneNode(true);

    // Assign project ID
    project.id = `project-${event.projectId}`;

    // Populate project information
    project.querySelector(".project-title").textContent = event.title;
    project.querySelector(".project-description").textContent = event.description;
    project.querySelector(".project-professor").textContent = event.professorUsername;

    // Configure join form
    const form = project.querySelector("form");

    if (form) {
        form.action = `/student/project/search/${event.projectId}/join`;
        console.log("Join form action:", form.action);
    }

    // Add project to the list on search page
    projectList.appendChild(project);

    updateEmptyProjectStatus();
}

stompClient.activate();
