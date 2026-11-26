# Cart Pendulum Control System

## Project Overview

### Objective
Develop a control strategy to mitigate the oscillation of loads during crane operations.

### Importance
Efficient loading and unloading of cargo with minimal load swinging to ensure safety and precision.

### Crane Type Focus
Overhead (bridge) crane, featuring:
- Parallel runways
- Traveling bridge
- Hoist for vertical movement

### Challenges Addressed
Precise positioning with minimal swing due to the flexible attachment of loads.

## Table of Contents
1. [Installation](#installation)
2. [Usage](#usage)
3. [Features](#features)
4. [Project Setup and Components](#project-setup-and-components)
5. [Control Strategy](#control-strategy)
6. [Implementation Details](#implementation-details)
7. [Visualization and GUI](#visualization-and-gui)
8. [Contributing](#contributing)
9. [License](#license)
10. [Contact](#contact)

## Installation
To set up this project, follow these steps:
1. Clone the repository: `git clone https://github.com/yourusername/your-repo-name.git`
2. Navigate to the project directory: `cd your-repo-name`
3. Install necessary dependencies (list dependencies and installation steps)

## Usage
1. Start the system by running (explain how to run your project)
2. Use the GUI to interact with the system
3. Monitor cart displacement and pendulum angular displacement

## Features
- Real-time control of load oscillation
- User-friendly graphical interface
- Visualization of displacement data
- Robust PI controller design

## Project Setup and Components

### Test Stand
- Resembles an overhead crane with:
  - Cart representing the crane
  - Pendulum simulating load oscillation

### Components
- **Cart Movement:** Propelled by a motor via a belt mechanism.
- **Pendulum Attachment:** Center of the cart, allowing free movement within the cart’s plane.
- **Encoders:** 
  - One for incremental cart position data (belt-attached).
  - One for angular incremental information about the pendulum (cart-attached).
- **Limit Switches:** Detect endpoints of the cart’s travel path.

## Control Strategy

### Mathematical Modeling
Includes both nonlinear and linear models of the cart-pendulum system.

### PI Controller
Design and development of a Proportional-Integral (PI) controller.

## Implementation Details

### Hardware
Control algorithm implemented on the Zynq board.

### Software
Development of a user-friendly GUI and visualization tools.

## Visualization and GUI
- Real-time display of cart displacement
- Angular displacement of the pendulum

## Contributing
Contributions are welcome! Please follow these steps to contribute:
1. Fork the repository
2. Create a new branch (`git checkout -b feature-branch`)
3. Commit your changes (`git commit -m 'Add feature'`)
4. Push to the branch (`git push origin feature-branch`)
5. Create a new Pull Request

## License
This project is licensed under the MIT License.

## Contact
For further inquiries, please contact [Hardik Dudhat](mailto:dudhathardik399@gmail.com).
