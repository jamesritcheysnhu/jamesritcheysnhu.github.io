---
layout: default
title: "James Ritchey | Software Engineering Portfolio"
permalink: /
---

***Strengths, goals, and values***

&nbsp;&nbsp;&nbsp;&nbsp;The work throughout this course and others, particularly those dealing with client-server architecture, mobile development, and full-stack development, have strengthened and reinforced my skills as a web developer and expanded into cross-platform technologies. My work in creating basic node.js server APIs in previous courses laid significant groundwork for completing this final project. A large part of being able to complete this work and other projects successfully also started from prior courses in which debugging was central.

&nbsp;&nbsp;&nbsp;&nbsp;While noting that most of these projects were solo efforts, it is important to understand the collaborative nature of software development and the need for clear code and documentation to verify and elaborate upon code. It is also useful to know when an algorithm like a merge or sort is necessary, what effect it might have on the application's efficiency in terms of memory or processing, and whether tools are available in the existing software ecosystem that fill these algorithmic needs without the need for reinventing the wheel. Each successive project completed strengthens my ability to better forsee and refine the requirements for an app's architecture and lay out its database schema. Lastly, various techniques like password hashing, encrypting sensitive data like a user token, validation, sanitization, and authentication/authorization play equally necessary roles in the overall goal of software security.


***Artifact summary***

&nbsp;&nbsp;&nbsp;&nbsp;The original EventTracker application artifact is a basic local application for a user to create and manage events and provide user notifications for those events. This provides the base for improvements in categories of engineering/design, algorithms/data structures, and databases. The design and architecture improvement informs the general structure of the code, and manner of interaction between user, client, and server. The model-view-viewmodel architecture of Android combined with a repository pattern provides a foundation for separation of concerns between database, server, and client application. Due to reliance on external resources, a threading model with server-side asynchronous functions and client-side post-database-access callbacks and viewmodel observers is used to reliably transfer data from input to output without disrupting application flow or cause race conditions. The login system, now using full client- and server-side validation and encryption, stores a hashed password and returns a user token, from which the user id can be derived and attached to every document created by that user. For data structures and algorithms, a filter feature is incorporated which allows finer-grained control over list results and demonstrates the ability to pick apart, restructure, and display data sets efficiently. The database, originally using the SQLite library, now uses the MongoDB NoSQL database, which requires a different type of repository implementation that considers the asynchronous and less reliable nature of remote connections versus local ones. Validation on the server and client ensures data contains the correct field types and is set within well-defined parameters to reduce the likelihood of unpredictable behavior.


EventTracker Code Review video:
[https://youtu.be/S5-xdo7XHNE](https://youtu.be/S5-xdo7XHNE)

View my GitHub Profile:
[https://github.com/jamesritcheysnhu](https://github.com/jamesritcheysnhu)

Narrative 1 - Engineering and Design:
[James Ritchey CS499 Final Enhancement 1.docx](/docs/James%20Ritchey%20CS499%20Final%20Enhancement%201.docx)

Narrative 2 - Data Structures and Algorithms:
[James Ritchey CS499 Final Enhancement 2.docx](/docs/James%20Ritchey%20CS499%20Final%20Enhancement%202.docx)

Narrative 3 - Databases:
[James Ritchey CS499 Final Enhancement 3.docx](/docs/James%20Ritchey%20CS499%20Final%20Enhancement%203.docx)

Professional Self-Assessment:
[James Ritchey CS499 Final Self Assessment.docx](/docs/James%20Ritchey%20CS499%20Final%20Self%20Assessment.docx)

