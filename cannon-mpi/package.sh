#!/bin/zsh
# Simple packaging helper that creates a tar.gz of the project root
projname="cannon-mpi"
rm -f ${projname}.tar.gz
tar -czf ${projname}.tar.gz README.md LICENSE matrix_multiplication.cpp numpy_matrix_multiplication.py buildrun_standalone.sh buildrun_multinode.sh generate_ground_truth.sh mpi_ecehadoop_hosts ecehadoop_hosts input
echo "Created ${projname}.tar.gz"
