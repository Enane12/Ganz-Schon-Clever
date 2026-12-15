const canvas = document.getElementById("gameCanvas");
const ctx = canvas.getContext("2d");



const username = localStorage.getItem('username');
const browserGeneratedSessionId = localStorage.getItem('browserGeneratedSessionId');
const lobby = localStorage.getItem('lobby');

const socket = new WebSocket('ws://localhost:8080/ws');

function sendGameAction(actionType, actionDetails) {
    const message = {
        type: actionType,
        die: {
            color: currentWhiteDieValue !== null ? 'WHITE' : actionDetails.color,
            value: actionDetails.value
        },
        field: actionDetails.field,
        position: actionDetails.position,
        username: username,
        browserGeneratedSessionId: browserGeneratedSessionId,
        lobbyName: lobby
    };
    currentWhiteDieValue = null;
    socket.send(JSON.stringify(message));
}
window.addEventListener('message', function(event) {
    if (event.data && event.data.type === 'gameStateUpdate') {
        handleGameUpdateMessage(event.data.scoreCards);
    }
}, false);

// Add state to track crossed out numbers
const yellowFieldState = {
    numbers: [
        [3,6,5,'X'],
        [2,1,'X',5],
        [1,'X',2,4],
        ['X',3,4,6]
    ],
    crossed: Array(4).fill().map(() => Array(4).fill(false)),  // 4x4 grid of false values
    selectedYellowDie: null, //  to track the selected yellow die value
    validMoves: Array(4).fill().map(() => Array(4).fill(false)) // Add tracking for valid moves
};

// Add green field state near the top with other state declarations
const greenFieldState = {
    conditions: ['','>=1', '>=2', '>=3', '>=4', '>=5', '>=1', '>=2', '>=3', '>=4', '>=5', '>=6'],
    crossed: Array(12).fill(null),  // Store written numbers
    currentPosition: 1,            // Track where to write next number
    selectedGreenDie: null,
    validMoves: Array(12).fill(false)
};

// orange field state
const orangeFieldState = {
    values: Array(12).fill(null),  // Store entered values
    currentPosition: 1,  // Start from second box (index 1)
    multipliers: ['', '', '', '', 'x2', '', '', 'x2', '', 'x2', '', 'x3'],  // Multiplier positions
    selectedOrangeDie: null,
    validMoves: Array(12).fill(false)
};

// Add purple field state
const purpleFieldState = {
    values: Array(12).fill(null),  // Store written numbers
    currentPosition: 1,            // Start from second box (index 1)
    selectedPurpleDie: null,
    validMoves: Array(12).fill(false)
};
// Add helper function to detect clicks in boxes
function isClickInBox(x, y, boxX, boxY, boxWidth, boxHeight) {
    return x >= boxX && x <= boxX + boxWidth &&
        y >= boxY && y <= boxY + boxHeight;
}

//  blue field state
const blueFieldState = {
    numbers: [
        ['', 2, 3, 4],
        [5, 6, 7, 8],
        [9, 10, 11, 12]
    ],
    crossed: Array(3).fill().map(() => Array(4).fill(false)),  // 3x4 grid of false values
    selectedBlueDie: null,
    selectedWhiteDie: null,
    validMoves: Array(3).fill().map(() => Array(4).fill(false)) // Track valid moves
};
function drawRoundRect(ctx, x,y, width, height, radius){
    ctx.beginPath();
    ctx.moveTo(x+radius, y);
    ctx.lineTo(x+width - radius,y);
    ctx.quadraticCurveTo(x+width, y, x+width, y+radius);
    ctx.lineTo(x+width , y+height - radius);
    ctx.quadraticCurveTo(x+width, y+height, x+width-radius, y+height);
    ctx.lineTo(x+radius ,y+height);
    ctx.quadraticCurveTo(x,y + height, x, y+height-radius);
    ctx.lineTo(x,y+radius);
    ctx.quadraticCurveTo(x,y , x+radius, y);
    ctx.fill();
    ctx.closePath();
    ctx.stroke();
}



function drawBoard(){
    ctx.font = "15px Arial"
    ctx.lineWidth = 2;
    ctx.textAlign = 'center';
    ctx.textBsline = 'middle';
    ctx.strokeStyle = "rgb(245, 245, 241)";

    ctx.fillStyle = "rgb(43, 43, 40)";
    ctx.fillRect(0, 0, canvas.width, canvas.height);

    // First line with number
    const numbers = [1,2,3,4,5,6];
    const valNumber = ['0','+1','0','X|6','!!!', '! | !!']

    ctx.shadowColor = 'rgba(241, 240, 237, 0.8)';
    ctx.shadowBlur = 5;
    ctx.shadowOffsetX = 2;
    ctx.shadowOffsetY = 2;

    drawRoundRect(ctx, 10,5, 50, 50, 10);
    drawRoundRect(ctx, 15,8, 40, 40, 10);

    numbers.forEach((num, index) =>{
        const x  = 80 + index * 50;
        const y  = 10;
        const xx = 70 + index * 50;
        const yy = 5;
        // ctx.strokeRect(x, 10, 120, 120);
        drawRoundRect(ctx, xx, yy, 40, 50, 8);
        ctx.fillStyle = 'white';
        drawRoundRect(ctx, x, y, 20, 20, 5);
        ctx.fillStyle = "rgb(43, 43, 40)";
        ctx.fillText(num.toString(), x+10, 25);
    });

    valNumber.forEach((val, index) =>{
        ctx.fillStyle = 'white';
        const x  = 90 + index * 50;
        ctx.fillText(val.toString(), x, 45);
    });
    ctx.fillStyle = "rgb(43, 43, 40)";

    //
    const values = ['','','','','','','','','','','','',];

    drawRoundRect(ctx, 10,65, 50, 50, 10);
    drawRoundRect(ctx, 15,70, 40, 40, 10);

    drawRoundRect(ctx, 70,65, 290, 50, 10);
    drawRoundRect(ctx, 75,70, 40, 40, 10);

    ctx.fillStyle = 'white';

    for(let i = 0; i<7;i++){
        const x = 140 + i *33;
        ctx.fillStyle = "rgb(43, 43, 40)";
        ctx.beginPath();
        ctx.arc(x,90,13,0,2*Math.PI);
        ctx.stroke();
    }

    // ctx.strokeRect(210,150, 820,100);
    ctx.fillStyle = 'white';
    ctx.fillStyle = "rgb(43, 43, 40)";

    //Last array - first part
    drawRoundRect(ctx, 10,125, 50, 50, 10);
    drawRoundRect(ctx, 15,130, 40, 40, 10);

    drawRoundRect(ctx, 70,125, 290, 50, 10);
    drawRoundRect(ctx, 75,130, 40, 40, 10);

    for(let i = 0; i<7;i++){
        const x = 140 + i *33;
        ctx.beginPath();
        ctx.arc(x,150,13,0,2*Math.PI);
        ctx.stroke();
    }
    ctx.fillStyle = 'white';
    ctx.fillText("+1",95,155);

    ctx.shadowColor = 'rgba(0, 0, 0, 0.0)';

    ctx.shadowColor = 'rgba(173, 152, 86, 0.8)';
    ctx.shadowBlur = 5;
    ctx.shadowOffsetX = 2;
    ctx.shadowOffsetY = 2;
    drawYellowSection();

    ctx.shadowColor = 'rgba(17, 90, 185, 0.8)';
    ctx.shadowBlur = 5;
    ctx.shadowOffsetX = -0.5;
    ctx.shadowOffsetY = 0.5;
    drawBlueSection();

    ctx.shadowColor = 'rgba(45, 185, 17, 0.8)';
    ctx.shadowBlur = 5;
    ctx.shadowOffsetX = -0.5;
    ctx.shadowOffsetY = 0.5;
    drawGreenSection();

    ctx.shadowColor = 'rgba(207, 161, 11, 0.8)';
    ctx.shadowBlur = 5;
    ctx.shadowOffsetX = -0.5;
    ctx.shadowOffsetY = 0.5;
    drawOrangeSection();

    ctx.shadowColor = 'rgba(225, 61, 247, 0.8)';
    ctx.shadowBlur = 5;
    ctx.shadowOffsetX = -0.5;
    ctx.shadowOffsetY = 0.5;
    drawLilaSection();
    ctx.shadowColor = 'rgba(0, 0, 0, 0)';

}


function drawYellowSection(){

    const startX = 20;
    const startY = 205;
    const boxWidth = 20;
    const boxHeight = 21;
    const radius = 5;
    const gap = 12;


    const cols = 4;
    const rows = 4;

    const values = [
        [3,6,5, 'X'],
        [2,1,'X', 5],
        [1,'X', 2,4],
        ['X',3,4,6]
    ];
    ctx.strokeStyle = "yellow";
    ctx.font = "12px Arial"

    for(let row = 0; row<rows; row++){
        const xStart = startX + boxWidth/2;
        const yStart = startY + row * (boxWidth + gap-5) +boxWidth-10;
        const xEnd   = startY + cols * (boxWidth + gap) +boxWidth/2 -235;

        drawArrow(ctx, xStart, yStart, xEnd+40, yStart);

    }

    for(let col = 0; col<cols; col++){
        const xStart = startX + col * (boxWidth+gap) + boxWidth/2;
        const yStart = startY + boxHeight/2;
        const yEnd   = startY + (rows - 1) * (boxWidth + gap) +boxWidth/2;

        drawArrow(ctx, xStart, yStart,xStart, yEnd+10);

    }

    const startXA = startX + boxWidth/2;
    const startYA = startY + boxHeight/2;

    const lastXA = startX + (cols - 1) * (boxWidth + gap) +boxWidth/2 +15;
    const lastYA = startY + (rows-1) * (boxHeight + gap) + boxHeight/2 ;

    drawArrow(ctx, startXA, startYA, lastXA, lastYA);


    for (let row = 0; row < 4; row++) {
        for (let col = 0; col < 4; col++) {
            const x = startX + col * (boxWidth + gap);
            const y = startY + row * (boxHeight + gap-5);

            ctx.strokeStyle = "yellow";
            ctx.strokeRect(10,195, 170,160);

            // Highlight valid moves
            if (yellowFieldState.validMoves[row][col]) {
                ctx.fillStyle = 'rgba(255, 255, 0, 0.2)'; // Yellow highlight
                ctx.fillRect(x, y, boxWidth, boxHeight);
                // Add a subtle pulsing border
                ctx.strokeStyle = 'rgba(255, 255, 0, 0.8)';
                ctx.lineWidth = 4;
                ctx.strokeRect(x, y, boxWidth, boxHeight);
                ctx.lineWidth = 1;
            }

            ctx.strokeStyle = "black";
            ctx.fillStyle = 'white';
            drawRoundRect(ctx, x, y, boxWidth, boxWidth, radius);

            ctx.fillStyle = 'black';
            const text = yellowFieldState.numbers[row][col];
            ctx.fillText(text.toString(), x + boxWidth / 2, y + boxHeight -5);

            // Draw X if crossed
            if (yellowFieldState.crossed[row][col]) {
                ctx.beginPath();
                ctx.strokeStyle = 'red';
                ctx.lineWidth = 2;
                ctx.moveTo(x + 3, y + 3);
                ctx.lineTo(x + boxWidth - 3, y + boxWidth - 3);
                ctx.moveTo(x + boxWidth - 3, y + 3);
                ctx.lineTo(x + 3, y + boxWidth - 3);
                ctx.stroke();
                ctx.lineWidth = 1;
                ctx.strokeStyle = "black";
            }
        }
    }

    let img = new Image();
    img.src = 'renard.png';

    img.onload = function(){
        ctx.drawImage(img, 140,280,img.width/14, img.height/14)
    }

////////////////////////vertical
    ctx.font = "12px Arial"
    ctx.strokeStyle = "white";

    ctx.fillStyle = 'green';
    drawRoundRect(ctx, 155, 260, boxWidth-2, boxWidth-2, radius);
    ctx.fillStyle = 'white';
    ctx.fillText('X', 165, 273);

    ctx.fillStyle = 'blue';
    drawRoundRect(ctx, 155, 205, boxWidth-2, boxWidth-2, radius);
    ctx.fillStyle = 'white';
    ctx.fillText('5', 165, 218);

    ctx.fillStyle = 'orange';
    drawRoundRect(ctx, 155, 235, boxWidth-2, boxWidth-2, radius);
    ctx.fillStyle = 'white';
    ctx.fillText('10', 165, 248);
////////////////////////

    ctx.fillStyle = 'yellow';
    drawRoundRect(ctx, 22, 325, boxWidth, boxWidth, radius-1);
    ctx.fillStyle = 'black';
    ctx.fillText('10', 30, 340);

    ctx.fillStyle = 'yellow';
    drawRoundRect(ctx, 55, 325, boxWidth, boxWidth, radius);
    ctx.fillStyle = 'black';
    ctx.fillText('14', 65, 340);

    ctx.fillStyle = 'yellow';
    drawRoundRect(ctx, 90, 325, boxWidth, boxWidth, radius);
    ctx.fillStyle = 'black';
    ctx.fillText('16', 100, 340);

    ctx.fillStyle = 'yellow';
    drawRoundRect(ctx, 125, 325, boxWidth, boxWidth, radius);
    ctx.fillStyle = 'black';
    ctx.fillText('20', 135, 340)
/////
    ctx.fillStyle = 'black';
    drawRoundRect(ctx, 155, 315, boxWidth, boxWidth, radius);
    ctx.fillStyle = 'white';
    ctx.fillText('+1', 165, 330)
}

function drawBlueSection(){
    const startX = 215;
    const startY = 205;
    const boxWidth = 20;
    const boxHeight =21
    const radius = 5;
    const gap = 15;


    const cols = 4;
    const rows = 3;


    const values = [
        ['',2,3, 4],
        [5,6,7,8],
        [9,10,11,12],
    ];

    ctx.strokeStyle = "rgb(7, 175, 231)";

    // drawStar(ctx, x + boxWidth / 2, y + boxHeight / 2, 5, radius, radius / 2);
    const circleValues = [1,2,4,7,11,16,22,29,37,46,56];
    const lineValus = [1,2,3,4,5,6,7,8,9,10,11];

    for(let i = 0; i<circleValues.length; i++){
        ctx.fillStyle = 'white';
        const x = startX + i * (gap-1) ;
        // drawRoundRect(ctx, x-10, startY, 12,10,1);
        ctx.fillStyle = "rgb(203, 235, 245)";
        ctx.textAlign = 'center';
        ctx.font = 'bold 10px Arial'
        ctx.fillText(circleValues[i], x-7, startY+7);
        ctx.fillStyle = "rgb(7, 175, 231)";;
        ctx.font = 'bold 12px Arial'
        ctx.fillText(lineValus[i], x-7, startY+30);
    }

    ctx.beginPath();
    ctx.moveTo(205,220);
    ctx.lineTo(355,220);
    ctx.stroke();

    ctx.font = "15px Arial"
    ctx.lineWidth = 0;
    ctx.textAlign = 'center';
    ctx.textBsline = 'middle';

    for(let row = 0; row<rows; row++){
        const xStart = startX + boxWidth/2;
        const yStart = startY + row * (boxWidth + gap-5) + boxWidth/2+35;
        const xEnd   = startY + cols * (boxWidth + gap) +boxWidth/2 -60;

        drawArrow(ctx, xStart-10, yStart, xEnd+30, yStart);

    }

    for(let col = 0; col<cols; col++){
        const xStart = startX + col * (boxWidth+gap-5) + boxWidth/2;
        const yStart = startY + boxHeight/2+50;
        const yEnd   = startY + (rows - 1) * (boxWidth + gap) +boxWidth/2;

        drawArrow(ctx, xStart-10, yStart-20,xStart-10, yEnd+48);
    }


    for (let row = 0; row < rows; row++) {
        for (let col = 0; col < cols; col++) {
            const x = startX + col * (boxWidth + gap-5);
            const y = startY + row * (boxHeight + gap-5);

            ctx.strokeStyle = "rgb(7, 175, 231)";;
            ctx.strokeRect(195,195, 170,160);

            if (row === 0 && col === 0) {
                // Skip drawing the empty rectangle
                continue;
            }

            ctx.strokeStyle = "rgb(34, 35, 36)";;
            ctx.fillStyle = 'white';
            drawRoundRect(ctx, x-10, y+35, boxWidth, boxWidth, radius);

            ctx.font = "12px Arial"
            ctx.fillStyle = "rgb(7, 175, 231)";;
            const text = values[row][col];
            ctx.fillText(text.toString(), x + boxWidth / 2-10, y + boxHeight+28);

        }
    }

    ctx.strokeStyle = "rgb(255, 255, 255)";;

    ctx.font = "15px Arial"

    ctx.fillStyle = 'orange';
    drawRoundRect(ctx, 330, 240, boxWidth, boxWidth, radius);
    ctx.fillStyle = 'white';
    ctx.fillText('5', 340, 255);

    ctx.fillStyle = 'yellow';
    drawRoundRect(ctx, 330, 270, boxWidth, boxWidth, radius);
    ctx.fillStyle = 'black';
    ctx.fillText('X', 340, 285);

    let img = new Image();
    img.src = 'renard.png';

    img.onload = function(){
        ctx.drawImage(img, 315,300,img.width/14, img.height/14)
    }
////////////////////////
    // ctx.fillStyle = 'black';
    // drawRoundRect(ctx, 560, 795, boxWidth-15, boxWidth-15, radius);
    // ctx.fillStyle = 'white';
    // ctx.fillText('5', 580, 825);
    ctx.font = "12px Arial"

    ctx.fillStyle = 'green';
    drawRoundRect(ctx, 237, 335, boxWidth-5, boxWidth-5, radius-3);
    ctx.fillStyle = 'white';
    ctx.fillText('5', 245, 347);

    ctx.fillStyle = 'purple';
    drawRoundRect(ctx, 267, 335, boxWidth-5, boxWidth-5, radius-3);
    ctx.fillStyle = 'white';
    ctx.fillText('6', 275, 347);

    ctx.fillStyle = 'black';
    drawRoundRect(ctx, 297, 335, boxWidth-5, boxWidth-5, radius-3);
    ctx.fillStyle = 'white';
    ctx.fillText('+1', 305, 347);


    drawReloadArrowsSet({
        centerX: 580,
        centerY: 820,
        radius: 10,
        arrowRadius: 10,
        numArrows: 3,
        arrowColor: 'white',
        arrowLineWidth: 2
    });

    for (let row = 0; row < 3; row++) {
        for (let col = 0; col < 4; col++) {
            // Skip first cell of first row (empty cell)
            if (row === 0 && col === 0) continue;

            const x = startX + col * (boxWidth + gap - 5);
            const y = startY + row * (boxHeight + gap - 5);

            // Draw crossed out X if cell is marked
            if (blueFieldState.crossed[row][col]) {
                ctx.beginPath();
                ctx.strokeStyle = 'red';
                ctx.lineWidth = 2;
                ctx.moveTo(x - 7, y + 38);
                ctx.lineTo(x + boxWidth - 13, y + boxHeight + 32);
                ctx.moveTo(x + boxWidth - 13, y + 38);
                ctx.lineTo(x - 7, y + boxHeight + 32);
                ctx.stroke();
                ctx.lineWidth = 1;
                ctx.strokeStyle = "rgb(34, 35, 36)";
            }

            // Highlight valid moves
            if (blueFieldState.validMoves[row][col]) {
                ctx.strokeStyle = 'rgba(0, 0, 255, 0.5)';
                ctx.lineWidth = 4;
                ctx.strokeRect(x - 10, y + 35, boxWidth, boxHeight);
                ctx.lineWidth = 1;
                ctx.strokeStyle = "rgb(34, 35, 36)";
            }
        }
    }


}

function drawGreenSection(){
    const startX = 10;
    const startY = 440;
    const boxWidth = 20;
    const boxHeight = 40;
    const radius = 5;
    const gap = 15;
    ctx.font = "20px Arial"
    ctx.fillStyle = 'black';

    const values = ['','>=1', '>=2','>=3','>=4','>=5','>=1', '>=2','>=3','>=4','>=5','>=6'];
    ctx.strokeStyle = "green";
    drawRoundRect(ctx,10,375, 360,60,10);
    ctx.fillStyle = 'white';

    drawArrow(ctx, 60,405, 350, 405);
    ctx.shadowColor = 'rgba(2, 2, 2, 0)';

    const circleValues = [1,3,6,10,15,21,28,36,45,55,66];
    ctx.strokeStyle = "rgb(34, 35, 36)";;
    for(let i = 0; i<circleValues.length; i++){
        ctx.fillStyle = 'white';
        const x = startX + i * (gap+15);
        drawRoundRect(ctx, x+35, startY-78, 25,25,15);
        ctx.fillStyle = 'green';
        ctx.textAlign = 'center';
        ctx.font = 'bold 13px Arial'
        ctx.fillText(circleValues[i], x+48 , startY-60);
    }
    ctx.font = "10px Arial"

    for(let i = 0; i<12;i++){
        ctx.fillStyle = 'white';
        const x = startX + i * (boxWidth + gap-6);
        const y = startY;
        drawRoundRect(ctx, x+10, y-45, boxWidth+2, boxWidth, radius);

        ctx.fillStyle = 'green';
        ctx.fillText(values[i], x + boxWidth / 2+10, y + boxHeight -70);
    }
    ctx.strokeStyle = "rgb(245, 245, 241)";

    // ctx.fillStyle = 'black';
    // drawRoundRect(ctx, 885, 960, 37, 37, radius);
    // ctx.fillStyle = 'green';
    // ctx.fillText('6', 905, 990);
    ctx.font = "14px Arial"

    ctx.fillStyle = 'purple';
    drawRoundRect(ctx, 283, 415, 18, 18, radius);
    ctx.fillStyle = 'white';
    ctx.fillText('6', 295, 430);

    let img = new Image();
    img.src = 'renard.png';

    img.onload = function(){
        ctx.drawImage(img, 210,410,img.width/14, img.height/14)
    }

    ctx.fillStyle = 'rgb(80, 179, 236)';
    drawRoundRect(ctx, 195, 415, 18, 18, radius);
    ctx.fillStyle = 'black';
    ctx.fillText('X', 205, 430);

    ctx.fillStyle = 'black';
    drawRoundRect(ctx, 138, 415, 18, 18, radius);
    ctx.fillStyle = 'white';
    ctx.fillText('+1', 147, 430);


    drawReloadArrowsSet({
        centerX: 985,
        centerY: 980,
        radius: 10,
        arrowRadius: 10,
        numArrows: 3,
        arrowColor: 'white',
        arrowLineWidth: 2
    });
    // Draw the values in the boxes
    for (let i = 0; i < 12; i++) {
        ctx.fillStyle = 'white';
        const x = startX + i * (boxWidth + gap - 6);
        const y = startY;
        drawRoundRect(ctx, x + 10, y - 45, boxWidth + 2, boxWidth, radius);

        // Draw the condition
        ctx.fillStyle = 'green';
        ctx.font = '10px Arial';
        ctx.fillText(values[i], x + boxWidth / 2 + 10, y + boxHeight - 70);

        // Draw the entered value if it exists
        // Draw X if the box is crossed out
        if (greenFieldState.crossed[i]) {
            ctx.beginPath();
            ctx.strokeStyle = 'red';
            ctx.lineWidth = 2;
            ctx.moveTo(x + 13, y - 42);
            ctx.lineTo(x + boxWidth + 9, y - 25);
            ctx.moveTo(x + boxWidth + 9, y - 42);
            ctx.lineTo(x + 13, y - 25);
            ctx.stroke();
            ctx.strokeStyle = "rgb(34, 35, 36)";
            ctx.lineWidth = 1;
        }

        // Highlight valid move position
        if (greenFieldState.validMoves[i]) {
            ctx.strokeStyle = 'rgba(0, 255, 0, 0.5)';
            ctx.lineWidth = 4;
            ctx.strokeRect(x + 10, y - 45, boxWidth + 2, boxWidth);
            ctx.lineWidth = 1;
            ctx.strokeStyle = "rgb(34, 35, 36)";
        }
    }

}

function drawOrangeSection(){
    const startX = 10;
    const startY = 460;
    const boxWidth = 22;
    const boxHeight =40
    const radius = 5;
    const gap = 12;
    ctx.strokeStyle = "orange";
    ctx.fillStyle = 'white';

    const values = ['','','','','x2','','','x2','','x2','','x3'];

    ctx.fillStyle = 'black';
    drawRoundRect(ctx, 10,445, 360,65,10);
    drawArrow(ctx, 60,470, 340, 470);


    ctx.strokeStyle = "rgb(34, 35, 36)";
    ctx.shadowColor = 'rgba(2, 2, 2, 0)';

    for(let i = 0; i<12;i++){
        ctx.fillStyle = 'white';
        const x = startX + i * (boxWidth + gap-6);
        const y = startY;
        drawRoundRect(ctx, x+15, y, boxWidth, boxWidth, radius);

        ctx.fillStyle = 'orange';
        ctx.fillText(values[i], x + boxWidth / 2+15, y + boxHeight -25);
    }

    ctx.strokeStyle = "rgb(245, 245, 241)";

    ctx.fillStyle = 'purple';
    drawRoundRect(ctx, 307, 490, 18, 18, radius);
    ctx.fillStyle = 'white';
    ctx.fillText('6', 317, 505);

    let img = new Image();
    img.src = 'renard.png';
    img.onload = function(){
        ctx.drawImage(img, 235,485,img.width/14, img.height/14)
    }

    ctx.fillStyle = 'black';
    drawRoundRect(ctx, 195, 490, 18, 18, radius);
    ctx.fillStyle = 'white';
    ctx.fillText('+1', 205, 505);

    ctx.fillStyle = 'yellow';
    drawRoundRect(ctx, 165, 490, 18, 18, radius);
    ctx.fillStyle = 'black';
    ctx.fillText('X', 175, 505);

    // ctx.fillStyle = 'black';
    // drawRoundRect(ctx, 295, 1100, 37, 37, radius);
    // ctx.fillStyle = 'white';
    // ctx.fillText('X', 310, 1130);


    drawReloadArrowsSet({
        centerX: 310,
        centerY: 1110,
        radius: 10,
        arrowRadius: 10,
        numArrows: 3,
        arrowColor: 'white',
        arrowLineWidth: 2
    });

    for (let i = 0; i < 12; i++) {
        ctx.fillStyle = 'white';
        const x = startX + i * (boxWidth + gap - 6);
        const y = startY;
        drawRoundRect(ctx, x + 15, y, boxWidth, boxWidth, radius);

        // Draw multiplier text
        ctx.fillStyle = 'orange';
        ctx.fillText(values[i], x + boxWidth / 2 + 15, y + boxHeight - 25);

        // Draw entered value if it exists
        if (orangeFieldState.values[i] !== null) {
            ctx.fillStyle = 'orange';
            ctx.font = '14px Arial';
            ctx.fillText(orangeFieldState.values[i].toString(), x + boxWidth / 2 + 15, y + boxHeight / 2);
        }

        // Highlight valid move position
        if (orangeFieldState.validMoves[i]) {
            ctx.strokeStyle = 'orange'; // Make the color black
            ctx.lineWidth = 3; // Increase line width for better visibility
            ctx.strokeRect(x + 15, y, boxWidth, boxWidth); // Draw the rectangle
            ctx.lineWidth = 1; // Reset line width
            ctx.strokeStyle = "rgb(34, 35, 36)"; // Reset stroke style
        }
    }
}

function drawLilaSection(){
    const startX = 10;
    const startY = 530;
    const boxWidth = 22;
    const boxHeight =40
    const radius = 5;
    const gap = 12;
    ctx.fillStyle = 'black';

    const values = ['','','','','','','','','','','','',];

    const val = ['','<','<','<','<','<','<','<','<','<','<','',];

    ctx.strokeStyle = "purple";
    drawRoundRect(ctx,10,520, 360,70,10);
    ctx.fillStyle = 'white';
    ctx.shadowColor = 'rgba(2, 2, 2, 0)';

    // drawRoundRect(ctx, 20,1160, 60, 60, 10);
    ctx.strokeStyle = "rgb(34, 35, 36)";;
    for(let i = 0; i<12;i++){
        ctx.fillStyle = 'white';
        const x = startX + i * (boxWidth + gap-5);
        const y = startY;

        ctx.font = "45px Arial"
        ctx.fillStyle = 'purple';
        ctx.fillText(val[i], x +20 + boxWidth / 2, y + boxHeight-2);

        ctx.font = "12px Arial"
        ctx.fillStyle = 'white';

        drawRoundRect(ctx, x+10, y+10, boxWidth, boxWidth, radius);

        ctx.fillStyle = 'black';
        ctx.fillText(values[i], x + boxWidth / 2, y + boxHeight -5);
    }

    ctx.strokeStyle = "rgb(245, 245, 241)";

    ctx.fillStyle = 'black';
    drawRoundRect(ctx, 340, 570, 18, 18, radius);
    ctx.fillStyle = 'white';
    ctx.fillText('+1', 350, 585);

    ctx.fillStyle = 'orange';
    drawRoundRect(ctx, 310, 570, 18, 18, radius);
    ctx.fillStyle = 'white';
    ctx.fillText('6', 320, 585);

    ctx.fillStyle = 'green';
    drawRoundRect(ctx, 282, 570, 18, 18, radius);
    ctx.fillStyle = 'white';
    ctx.fillText('X', 290, 585);

    // ctx.fillStyle = 'black';
    // drawRoundRect(ctx, 715, 1230, 37, 37, radius);
    // ctx.fillStyle = 'purple';
    // ctx.fillText('6', 732, 1260);

    let img = new Image();
    img.src = 'renard.png';
    img.onload = function(){
        ctx.drawImage(img, 210,565,img.width/14, img.height/14)
    }

    ctx.fillStyle = 'yellow';
    drawRoundRect(ctx, 195, 570, 18, 18, radius);
    ctx.fillStyle = 'black';
    ctx.fillText('X', 205, 585);

    ctx.fillStyle = 'black';
    drawRoundRect(ctx, 165, 570, 18, 18, radius);
    ctx.fillStyle = 'white';
    ctx.fillText('+1', 175, 585);

    ctx.fillStyle = 'rgb(80, 179, 236)';
    drawRoundRect(ctx, 135, 570, 18, 18, radius);
    ctx.fillStyle = 'white';
    ctx.fillText('X', 145, 585);

    // Draw the entered values
    for (let i = 0; i < 12; i++) {
        const x = startX + i * (boxWidth + gap - 5);
        const y = startY;

        // Draw the box
        ctx.fillStyle = 'white';
        drawRoundRect(ctx, x + 10, y + 10, boxWidth, boxWidth, radius);

        // Draw the entered value if it exists
        if (purpleFieldState.values[i] !== null) {
            ctx.fillStyle = 'purple';
            ctx.font = '14px Arial';
            ctx.fillText(purpleFieldState.values[i].toString(), x + boxWidth/2 + 10, y + boxHeight/2 + 5);
        }

        // Highlight valid move position
        if (purpleFieldState.validMoves[i]) {
            ctx.strokeStyle = 'rgba(128, 0, 128, 0.5)';
            ctx.lineWidth = 4;
            ctx.strokeRect(x + 10, y + 10, boxWidth, boxWidth);
            ctx.lineWidth = 3;
            ctx.strokeStyle = "rgb(34, 35, 36)";
        }
    }
}

drawBoard();

function drawArrow(context, fromX, fromY, toX, toY){
    const dx = toX - fromX;
    const dy = toY -fromY;
    const angle = Math.atan2(dy,dx);

    context.beginPath();
    context.moveTo(fromX,fromY);
    context.lineTo(toX, toY);
    context.stroke();

    const arrowSize =7;

    const leftAngle = angle - Math.PI/6;
    const rightAngle = angle + Math.PI/6;

    //Pfeile
    context.beginPath();
    context.moveTo(toX, toY);
    context.lineTo(toX-arrowSize*Math.cos(leftAngle), toY - arrowSize*Math.sin(leftAngle));
    context.stroke();

    context.beginPath();
    context.moveTo(toX, toY);
    context.lineTo(toX-arrowSize*Math.cos(rightAngle), toY - arrowSize*Math.sin(rightAngle));
    context.stroke();
}

let currentWhiteDieValue = null;
function handleDiceSelection(diceInfo,whiteDie,blueDie) {
    if (diceInfo.color === 'WHITE') {
        currentWhiteDieValue = parseInt(diceInfo.value);
    }
    if (diceInfo.color === 'YELLOW' || diceInfo.color === 'WHITE') {
        yellowFieldState.selectedYellowDie = parseInt(diceInfo.value);

        // Reset and recalculate valid moves
        yellowFieldState.validMoves = Array(4).fill().map(() => Array(4).fill(false));
        let hasValidMove = false;

        // Check each cell for valid moves
        for (let row = 0; row < 4; row++) {
            for (let col = 0; col < 4; col++) {
                if (yellowFieldState.numbers[row][col] === yellowFieldState.selectedYellowDie &&
                    !yellowFieldState.crossed[row][col] &&
                    yellowFieldState.numbers[row][col] !== 'X') {
                    yellowFieldState.validMoves[row][col] = true;
                    hasValidMove = true;
                }
            }
        }

        if (!hasValidMove) {
            yellowFieldState.selectedYellowDie = null;
            console.log('No valid moves available for this yellow die value');
        }

        // Redraw board to show highlighting
        drawBoard();
    }
    if (diceInfo.color === 'GREEN'|| diceInfo.color === 'WHITE') {
        // If the same die is selected again, clear the selection
        if (greenFieldState.selectedGreenDie === parseInt(diceInfo.value)) {
            greenFieldState.selectedGreenDie = null;
            greenFieldState.validMoves = Array(11).fill(false);
            drawBoard();
            return;
        }

        greenFieldState.selectedGreenDie = parseInt(diceInfo.value);

        // Reset valid moves
        greenFieldState.validMoves = Array(11).fill(false);

        // Only check for valid moves if we haven't filled all spaces
        if (greenFieldState.currentPosition < 11) {
            // Get the condition for the current position
            const currentCondition = greenFieldState.conditions[greenFieldState.currentPosition];

            // Parse the condition (e.g., ">=5" becomes { operator: ">=", value: 5 })
            const operator = currentCondition.substring(0, 2);
            const requiredValue = parseInt(currentCondition.substring(2));

            // Check if the die value meets the condition
            let isValid = false;
            const dieValue = greenFieldState.selectedGreenDie;
            switch (operator) {
                case '>=':
                    isValid = dieValue>= requiredValue;
                    break;
                case '<=':
                    isValid = dieValue <= requiredValue;
                    break;
            }
            // Mark current position as valid if condition is met
            if (isValid) {
                greenFieldState.validMoves[greenFieldState.currentPosition] = true;
            }
        }

        drawBoard();
    }

    if (diceInfo.color === 'ORANGE' || diceInfo.color === 'WHITE') {
        // If same die selected again, clear selection
        if (orangeFieldState.selectedOrangeDie === parseInt(diceInfo.value)) {
            orangeFieldState.selectedOrangeDie = null;
            orangeFieldState.validMoves = Array(12).fill(false);
            drawBoard();
            return;
        }

        orangeFieldState.selectedOrangeDie = parseInt(diceInfo.value);

        // Reset valid moves
        orangeFieldState.validMoves = Array(12).fill(false);

        // Only check for valid moves if we haven't filled all spaces
        if (orangeFieldState.currentPosition < 12) {
            // Get multiplier for current position
            const multiplier = orangeFieldState.multipliers[orangeFieldState.currentPosition];

            // Calculate value with multiplier
            let valueToWrite = orangeFieldState.selectedOrangeDie;
            if (multiplier === 'x2') {
                valueToWrite *= 2;
            } else if (multiplier === 'x3') {
                valueToWrite *= 3;
            }

            // Mark current position as valid
            orangeFieldState.validMoves[orangeFieldState.currentPosition] = true;
        }

        drawBoard();
    }
    if (diceInfo.color === 'PURPLE' || diceInfo.color === 'WHITE') {
        // If same die selected again, clear selection
        if (purpleFieldState.selectedPurpleDie === parseInt(diceInfo.value)) {
            purpleFieldState.selectedPurpleDie = null;
            purpleFieldState.validMoves = Array(12).fill(false);
            drawBoard();
            return;
        }

        purpleFieldState.selectedPurpleDie = parseInt(diceInfo.value);
        purpleFieldState.validMoves = Array(12).fill(false);

        // Only check for valid moves if we haven't filled all spaces
        if (purpleFieldState.currentPosition < 12) {
            const previousValue = purpleFieldState.values[purpleFieldState.currentPosition - 1];
            const selectedValue = purpleFieldState.selectedPurpleDie;

            // If it's the first number (position 1) or after a 6, any number is valid
            if (purpleFieldState.currentPosition === 1 ||
                (previousValue === 6)) {
                purpleFieldState.validMoves[purpleFieldState.currentPosition] = true;
            }
            // Otherwise, the new number must be greater than the previous one
            else if (selectedValue > previousValue) {
                purpleFieldState.validMoves[purpleFieldState.currentPosition] = true;
            }
        }

        drawBoard();
    }
    // Store the selected die value in the appropriate state
    if (diceInfo.color === 'BLUE' || diceInfo.color === 'WHITE') {
        let sum = whiteDie.value + blueDie.value;
        blueFieldState.selectedBlueDie =sum;


        // Reset valid moves
        blueFieldState.validMoves = Array(3).fill().map(() => Array(4).fill(false));

        // Only calculate valid moves if both dice are selected

        // Check each cell
        for (let row = 0; row < 3; row++) {
            for (let col = 0; col < 4; col++) {
                if (row === 0 && col === 0) continue; // Skip empty cell

                if (blueFieldState.numbers[row][col] === blueFieldState.selectedBlueDie && !blueFieldState.crossed[row][col]) {
                    blueFieldState.validMoves[row][col] = true;
                }
            }
        }
    }

    drawBoard();
}
// Modify yellow field click handling
function handleYellowFieldClick(row, col) {
    const fieldMap = {
        // Row 0
        '0,0': 'lth', // left three
        '0,1': 'ls',  // left six
        '0,2': 'lf',  // left five

        // Row 1
        '1,0': 'lt',  // left two
        '1,1': 'ro',  // right one
        '1,2': 'rf',  // right five

        // Row 2
        '2,0': 'lo',  // left one
        '2,1': 'rt',  // right two
        '2,2': 'rfo', // right four

        // Row 3
        '3,0': 'rth', // right three
        '3,1': 'lfo', // left four
        '3,2': 'rs'   // right six
    };

    const position = `${row},${col}`;
    const fieldName = fieldMap[position];
    if (yellowFieldState.validMoves[row][col]) {
        sendGameAction('PickDice', {
            value: yellowFieldState.numbers[row][col],
            color: 'YELLOW',
            field: 0,
            position: fieldName
        });

        yellowFieldState.crossed[row][col] = true;
        yellowFieldState.validMoves = Array(4).fill().map(() => Array(4).fill(false));
        yellowFieldState.selectedYellowDie = null;
        drawBoard();
        resetAllValidMoves();

    }
}

// Modify green field click handling
function handleGreenFieldClick(index) {
    if (greenFieldState.validMoves[index] && index === greenFieldState.currentPosition) {
        sendGameAction('PickDice', {
            value: greenFieldState.selectedGreenDie,
            color: 'GREEN',
            field: 2
        });

        greenFieldState.crossed[index] = true;
        greenFieldState.currentPosition++;
        greenFieldState.selectedGreenDie = null;
        greenFieldState.validMoves = Array(12).fill(false);
        drawBoard();
        resetAllValidMoves();

    }
}

// Modify orange field click handling
function handleOrangeFieldClick(index) {
    if (orangeFieldState.validMoves[index] && index === orangeFieldState.currentPosition) {
        const multiplier = orangeFieldState.multipliers[index];
        let valueToWrite = orangeFieldState.selectedOrangeDie;

        if (multiplier === 'x2') {
            valueToWrite *= 2;
        } else if (multiplier === 'x3') {
            valueToWrite *= 3;
        }

        sendGameAction('PickDice', {
            index: index,
            value: valueToWrite,
            originalDiceValue: orangeFieldState.selectedOrangeDie,
            color: 'ORANGE',
            field: 3
        });

        orangeFieldState.values[index] = valueToWrite;
        orangeFieldState.currentPosition++;
        orangeFieldState.selectedOrangeDie = null;
        orangeFieldState.validMoves = Array(12).fill(false);
        drawBoard();
        resetAllValidMoves();

    }
}

// Modify purple field click handling
function handlePurpleFieldClick(index) {
    if (purpleFieldState.validMoves[index] && index === purpleFieldState.currentPosition) {
        sendGameAction('PickDice', {
            index: index,
            value: purpleFieldState.selectedPurpleDie,
            color: 'PURPLE',
            field: 4


        });

        purpleFieldState.values[index] = purpleFieldState.selectedPurpleDie;
        purpleFieldState.currentPosition++;
        purpleFieldState.selectedPurpleDie = null;
        purpleFieldState.validMoves = Array(12).fill(false);
        drawBoard();
        resetAllValidMoves();

    }
}

// Modify blue field click handling
function handleBlueFieldClick(row, col) {
    const numberMap = [
        [0, 0], // Empty cell
        [0, 1], // 2
        [0, 2], // 3
        [0, 3], // 4
        [1, 0], // 5
        [1, 1], // 6
        [1, 2], // 7
        [1, 3], // 8
        [2, 0], // 9
        [2, 1], // 10
        [2, 2], // 11
        [2, 3]  // 12
    ];
    if (blueFieldState.validMoves[row][col]) {
        sendGameAction('PickDice', {
            value: blueFieldState.numbers[row][col],
            blueDieValue: blueFieldState.selectedBlueDie,
            color: 'BLUE',
            field: 1


        });

        blueFieldState.crossed[row][col] = true;
        blueFieldState.selectedBlueDie = null;
        blueFieldState.selectedWhiteDie = null;
        blueFieldState.validMoves = Array(3).fill().map(() => Array(4).fill(false));
        drawBoard();
        resetAllValidMoves();

    }
}

canvas.addEventListener("click", (event) => {
    const rect = canvas.getBoundingClientRect();
    const mouseX = event.clientX - rect.left;
    const mouseY = event.clientY - rect.top;

    // Yellow field
    const yellowStartX = 20, yellowStartY = 205, yellowBoxWidth = 20, yellowBoxHeight = 21, yellowGap = 12;
    for (let row = 0; row < 4; row++) {
        for (let col = 0; col < 4; col++) {
            const x = yellowStartX + col * (yellowBoxWidth + yellowGap);
            const y = yellowStartY + row * (yellowBoxHeight + yellowGap - 5);
            if (isClickInBox(mouseX, mouseY, x, y, yellowBoxWidth, yellowBoxHeight)) {
                handleYellowFieldClick(row, col);
                return;
            }
        }
    }

    // Green field
    const greenStartX = 20, greenStartY = 395, greenBoxWidth = 22, greenBoxHeight = 20, greenGap = 9;
    for (let i = 0; i < 12; i++) {
        const x = greenStartX + i * (greenBoxWidth + greenGap);
        const y = greenStartY;
        if (isClickInBox(mouseX, mouseY, x, y, greenBoxWidth, greenBoxHeight)) {
            handleGreenFieldClick(i);
            return;
        }
    }

    // Orange field
    const orangeStartX = 25, orangeStartY = 460, orangeBoxWidth = 22, orangeBoxHeight = 22, orangeGap = 12;
    for (let i = 0; i < 12; i++) {
        const x = orangeStartX + i * (orangeBoxWidth + orangeGap - 6);
        const y = orangeStartY;
        if (isClickInBox(mouseX, mouseY, x, y, orangeBoxWidth, orangeBoxHeight)) {
            handleOrangeFieldClick(i);
            return;
        }
    }

    // Purple field
    const purpleStartX = 20, purpleStartY = 530, purpleBoxWidth = 22, purpleBoxHeight = 22, purpleGap = 12;
    for (let i = 0; i < 12; i++) {
        const x = purpleStartX + i * (purpleBoxWidth + purpleGap - 5);
        const y = purpleStartY + 10;
        if (isClickInBox(mouseX, mouseY, x, y, purpleBoxWidth, purpleBoxHeight)) {
            handlePurpleFieldClick(i);
            return;
        }
    }

    // Blue field
    const blueStartX = 205, blueStartY = 240, blueBoxWidth = 20, blueBoxHeight = 21, blueGap = 15;
    for (let row = 0; row < 3; row++) {
        for (let col = 0; col < 4; col++) {
            if (row === 0 && col === 0) continue;

            const x = blueStartX + col * (blueBoxWidth + blueGap - 5);
            const y = blueStartY + (row - 1) * (blueBoxHeight + blueGap - 5);

            if (isClickInBox(mouseX, mouseY, x - 10, y + 35, blueBoxWidth, blueBoxHeight)) {
                handleBlueFieldClick(row, col);
                return;
            }
        }
    }
});

function drawReloadArrowsSet(options) {
    const {
        centerX,
        centerY,
        radius,
        arrowRadius,
        numArrows,
        arrowColor,
        arrowLineWidth
    } = options;

    const angleBetweenArrows = (2 * Math.PI) / numArrows;

    ctx.strokeStyle = arrowColor;
    ctx.lineWidth = arrowLineWidth;

    for (let i = 0; i < numArrows; i++) {
        const startAngle = i * angleBetweenArrows;
        const endAngle = startAngle + Math.PI / 2;

        const arrowCenterX = centerX + radius * Math.cos(startAngle + Math.PI / 4);
        const arrowCenterY = centerY + radius * Math.sin(startAngle + Math.PI / 4);

        ctx.beginPath();
        ctx.arc(arrowCenterX, arrowCenterY, arrowRadius, startAngle, endAngle);
        ctx.stroke();

        const arrowTipX = arrowCenterX + arrowRadius * Math.cos(endAngle);
        const arrowTipY = arrowCenterY + arrowRadius * Math.sin(endAngle);

        ctx.beginPath();
        ctx.moveTo(arrowTipX, arrowTipY);
        ctx.lineTo(
            arrowTipX - 10 * Math.cos(endAngle - Math.PI / 6),
            arrowTipY - 10 * Math.sin(endAngle - Math.PI / 6)
        );
        ctx.moveTo(arrowTipX, arrowTipY);
        ctx.lineTo(
            arrowTipX - 10 * Math.cos(endAngle + Math.PI / 6),
            arrowTipY - 10 * Math.sin(endAngle + Math.PI / 6)
        );
        ctx.stroke();
    }
}

/*
function handleGameUpdateMessage(message) {
    console.log("Received game state update:", message);

    // Parse the game state
    const state = JSON.parse(message);

    // Update yellow field
    if (state.yellowField) {
        const yellowState = JSON.parse(state.yellowField);
        Object.entries(yellowState).forEach(([position, isCrossed]) => {
            const [row, col] = getYellowFieldCoordinates(position);
            if (row !== -1 && col !== -1) {
                yellowFieldState.crossed[row][col] = isCrossed;
            }
        });
    }

    // Update blue field
    if (state.blueField) {
        const blueState = JSON.parse(state.blueField);
        Object.entries(blueState).forEach(([number, isCrossed]) => {
            const [row, col] = getBlueFieldCoordinates(parseInt(number));
            if (row !== -1 && col !== -1) {
                blueFieldState.crossed[row][col] = isCrossed;
            }
        });
    }

    // Update green field
    if (state.greenField) {
        const greenValues = JSON.parse(state.greenField);
        greenFieldState.crossed = greenValues.map(value => value !== null);
        greenFieldState.currentPosition = greenValues.filter(value => value !== null).length + 1;
    }

    // Update orange field
    if (state.orangeField) {
        const orangeValues = JSON.parse(state.orangeField);
        orangeFieldState.values = orangeValues;
        orangeFieldState.currentPosition = orangeValues.filter(value => value !== null).length + 1;
    }

    // Update purple field
    if (state.purpleField) {
        const purpleValues = JSON.parse(state.purpleField);
        purpleFieldState.values = purpleValues;
        purpleFieldState.currentPosition = purpleValues.filter(value => value !== null).length + 1;
    }

    // Redraw the board to reflect updates
    drawBoard();
}
//window.handleGameUpdateMessage = handleGameUpdateMessage;
function getYellowFieldCoordinates(position) {
    const fieldMap = {
        // Row 0
        '0,0': 'lth', // left three
        '0,1': 'ls',  // left six
        '0,2': 'lf',  // left five

        // Row 1
        '1,0': 'lt',  // left two
        '1,1': 'ro',  // right one
        '1,2': 'rf',  // right five

        // Row 2
        '2,0': 'lo',  // left one
        '2,1': 'rt',  // right two
        '2,2': 'rfo', // right four

        // Row 3
        '3,0': 'rth', // right three
        '3,1': 'lfo', // left four
        '3,2': 'rs'   // right six
    };
    for (const [key, value] of Object.entries(fieldMap)) {
        if (value === position) {
            const [row, col] = key.split(',').map(Number);
            return [row, col];
        }
    }
    return [-1, -1]; // Not found
}*/
function resetAllValidMoves() {
    // Reset Yellow field
    yellowFieldState.validMoves = Array(4).fill().map(() => Array(4).fill(false));
    yellowFieldState.selectedYellowDie = null;

    // Reset Blue field
    blueFieldState.validMoves = Array(3).fill().map(() => Array(4).fill(false));
    blueFieldState.selectedBlueDie = null;
    blueFieldState.selectedWhiteDie = null;

    // Reset Green field
    greenFieldState.validMoves = Array(12).fill(false);
    greenFieldState.selectedGreenDie = null;

    // Reset Orange field
    orangeFieldState.validMoves = Array(12).fill(false);
    orangeFieldState.selectedOrangeDie = null;

    // Reset Purple field
    purpleFieldState.validMoves = Array(12).fill(false);
    purpleFieldState.selectedPurpleDie = null;

    // Redraw the board to clear highlights
    drawBoard();
}
function resetScoreCard() {
    // Reset Yellow field state
    yellowFieldState.crossed = Array(4).fill().map(() => Array(4).fill(false));
    yellowFieldState.selectedYellowDie = null;
    yellowFieldState.validMoves = Array(4).fill().map(() => Array(4).fill(false));
    yellowFieldState.numbers = [
        [3,6,5,'X'],
        [2,1,'X',5],
        [1,'X',2,4],
        ['X',3,4,6]
    ];

    // Reset Blue field state
    blueFieldState.crossed = Array(3).fill().map(() => Array(4).fill(false));
    blueFieldState.selectedBlueDie = null;
    blueFieldState.selectedWhiteDie = null;
    blueFieldState.validMoves = Array(3).fill().map(() => Array(4).fill(false));
    blueFieldState.numbers = [
        ['',2,3,4],
        [5,6,7,8],
        [9,10,11,12]
    ];

    greenFieldState.crossed = Array(12).fill(null);
    greenFieldState.currentPosition = 1;
    greenFieldState.selectedGreenDie = null;
    greenFieldState.validMoves = Array(12).fill(false);
    greenFieldState.conditions = ['','>=1', '>=2', '>=3', '>=4', '>=5', '>=1', '>=2', '>=3', '>=4', '>=5', '>=6'];

    orangeFieldState.values = Array(12).fill(null);
    orangeFieldState.currentPosition = 1;
    orangeFieldState.selectedOrangeDie = null;
    orangeFieldState.validMoves = Array(12).fill(false);
    orangeFieldState.multipliers = ['', '', '', '', 'x2', '', '', 'x2', '', 'x2', '', 'x3'];

    purpleFieldState.values = Array(12).fill(null);
    purpleFieldState.currentPosition = 1;
    purpleFieldState.selectedPurpleDie = null;
    purpleFieldState.validMoves = Array(12).fill(false);

    currentWhiteDieValue = null;

    drawBoard();

    sendGameAction('ResetScoreCard', {
        username: username,
        browserGeneratedSessionId: browserGeneratedSessionId,
        lobbyName: lobby
    });
}

