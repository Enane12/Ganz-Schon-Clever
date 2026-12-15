// Global variables for Three.js
let scene, camera, renderer;
let diceMeshes = [];
let rollButton;
let raycaster, mouse; // Raycaster and mouse for click detection
const diceSize = 3.2;
const discardedDice = [];
const faceValuesMapping = [1, 2, 3, 4, 5, 6]; // Mapping des valeurs des faces

// Initialize the 3D scene
function initThreeJS() {
    scene = new THREE.Scene();

    camera = new THREE.PerspectiveCamera(75, 2, 0.1, 1000);
    camera.position.z = 16;

    renderer = new THREE.WebGLRenderer({ alpha: true });
    renderer.setSize(300, 150);
    renderer.setClearColor(0x000000, 0);
    document.getElementById('dice-throw-area').appendChild(renderer.domElement);

    const light = new THREE.AmbientLight(0xffffff);
    scene.add(light);

    raycaster = new THREE.Raycaster(); // Initialize Raycaster
    mouse = new THREE.Vector2(); // Track mouse position

    createStaticDice();
    animate();
}

// Create dice with textures and values
function createStaticDice() {
    const loader = new THREE.TextureLoader();
    const diceFaces = ['./1.PNG', './2.PNG', './3.PNG', './4.PNG', './5.PNG', './6.PNG'];
    const colors = [0xffffff, 0xffff00, 0x0000ff, 0x00ff00, 0xffa500, 0xee82ee];

    for (let i = 0; i < 6; i++) {
        const materials = diceFaces.map(face => {
            const texture = loader.load(face);
            return new THREE.MeshBasicMaterial({
                map: texture,
                color: colors[i],
            });
        });

        const geometry = new THREE.BoxGeometry(diceSize, diceSize, diceSize);
        const dice = new THREE.Mesh(geometry, materials);

        const offset = 4.0; // Grid spacing
        dice.position.set(
            (i % 3 - 1) * offset,
            Math.floor(i / 3) * -offset + 1.5,
            0
        );

        dice.userData = { value: 1 }; // Default value
        diceMeshes.push(dice);
        scene.add(dice);
    }
}

// Animation loop
function animate() {
    requestAnimationFrame(animate);
    renderer.render(scene, camera);
}

// Roll the dice and update their values
function rollDice() {
    discardedDice.length = 0; // Clear discarded dice array

    diceMeshes.forEach(die => {
        // Generate random target rotation
        const targetRotation = {
            x: Math.floor(Math.random() * 4) * (Math.PI / 2),
            y: Math.floor(Math.random() * 4) * (Math.PI / 2),
            z: Math.floor(Math.random() * 4) * (Math.PI / 2),
        };

        gsap.to(die.rotation, {
            x: targetRotation.x,
            y: targetRotation.y,
            z: targetRotation.z,
            duration: 2,
            ease: "power3.out",
            onComplete: () => updateDiceValue(die, targetRotation),
        });
    });
}

// Update dice value based on its rotation
function updateDiceValue(die, rotation) {
    const value = faceValuesMapping[Math.floor(Math.random() * 6)];
    die.userData.value = value;
    console.log(`Dice Value Updated: ${value}`);
}

// Handle mouse click and select die
function onMouseClick(event) {
    mouse.x = (event.clientX / window.innerWidth) * 2 - 1;
    mouse.y = -(event.clientY / window.innerHeight) * 2 + 1;

    raycaster.setFromCamera(mouse, camera);

    const intersects = raycaster.intersectObjects(diceMeshes);

    if (intersects.length > 0) {
        const selectedDie = intersects[0].object;
        handleDieClick(selectedDie);
    }
}

// Handle die click: move lower value dice to discard zone
function handleDieClick(selectedDie) {
    const selectedValue = selectedDie.userData.value;
    console.log(`Selected Die Value: ${selectedValue}`);

    diceMeshes.forEach(die => {
        if (die.userData.value < selectedValue && !discardedDice.includes(die)) {
            discardedDice.push(die);

            // Animate movement to discard zone
            gsap.to(die.position, {
                x: Math.random() * 6 - 3, // Random position in discard area
                y: -6, // Position in discard zone (below dice area)
                z: 0, // Keep z constant
                duration: 1,
                ease: "power3.out",
            });
        }
    });
}

// Event listeners
document.addEventListener('DOMContentLoaded', function () {
    initThreeJS();
    rollButton = document.getElementById('roll-button');
    rollButton.addEventListener('click', rollDice);
});
